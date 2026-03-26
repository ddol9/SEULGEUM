from __future__ import annotations

import asyncio
import json
import logging
import operator
import os
from typing import Annotated, TypedDict

from dotenv import load_dotenv
from langgraph.graph import END, START, StateGraph
from openai import AsyncOpenAI
from pydantic import BaseModel, Field, ValidationError
from redis.asyncio import Redis


# =========================
# Environment
# =========================
load_dotenv()

OPENAI_API_KEY = os.getenv("OPENAI_API_KEY", "")
OPENAI_MODEL = os.getenv("OPENAI_MODEL", "gpt-4.1-mini")
REDIS_URL = os.getenv("REDIS_URL", "redis://redis:6379/0")
INPUT_QUEUE = os.getenv("INPUT_QUEUE", "session_result_queue")
OUTPUT_QUEUE = os.getenv("OUTPUT_QUEUE", "feedback_report_queue")
DLQ_QUEUE = os.getenv("DLQ_QUEUE", "feedback_report_dlq")
WORKER_CONCURRENCY = int(os.getenv("WORKER_CONCURRENCY", "10"))
LOG_LEVEL = os.getenv("LOG_LEVEL", "INFO").upper()
OPENAI_TIMEOUT_SECONDS = float(os.getenv("OPENAI_TIMEOUT_SECONDS", "60"))

required_keys = [
    "OPENAI_API_KEY",
    "OPENAI_MODEL",
    "REDIS_URL",
    "INPUT_QUEUE",
    "OUTPUT_QUEUE",
    "DLQ_QUEUE",
]

missing_keys = [k for k in required_keys if not os.getenv(k)]
if missing_keys:
    raise RuntimeError(f"Missing required environment variables: {', '.join(missing_keys)}")

logging.basicConfig(
    level=getattr(logging, LOG_LEVEL, logging.INFO),
    format="%(asctime)s [%(levelname)s] %(message)s",
)
logger = logging.getLogger(__name__)


# =========================
# Error type helpers
# =========================
AI_ERROR = "AI_ERROR"
DATA_ERROR = "DATA_ERROR"


def classify_error_type(errors: list[str]) -> str:
    if not errors:
        return AI_ERROR

    data_error_prefixes = (
        "input_validation_error",
        "json_decode_error",
    )

    for err in errors:
        if any(err.startswith(prefix) for prefix in data_error_prefixes):
            return DATA_ERROR

    return AI_ERROR


def build_failed_payload(
    session_id: str | None,
    errors: list[str],
    raw_input=None,
) -> dict:
    return {
        "sessionId": session_id,
        "status": "failed",
        "errorType": classify_error_type(errors),
        "errors": errors,
        "raw_input": raw_input,
    }


# =========================
# Clients
# =========================
openai_client = AsyncOpenAI(
    api_key=OPENAI_API_KEY,
    timeout=OPENAI_TIMEOUT_SECONDS,
)
redis_client = Redis.from_url(REDIS_URL, decode_responses=True)
semaphore = asyncio.Semaphore(WORKER_CONCURRENCY)


# =========================
# Input / Output Schemas
# =========================
class StoryChoice(BaseModel):
    episodeKey: str
    episodeTitle: str
    selectedOption: str
    description: str
    balanceDelta: int
    reportCategory: str


class WrongQuestion(BaseModel):
    questionText: str
    correctAnswer: str


class QuizSummary(BaseModel):
    totalCount: int
    correctCount: int
    wrongQuestions: list[WrongQuestion] = Field(default_factory=list)


class SessionInput(BaseModel):
    sessionId: str
    finalBalance: int
    storyChoices: list[StoryChoice]
    quizSummary: QuizSummary


class FeedbackBlock(BaseModel):
    FinKnow: str
    FinAct: str
    FinImpulse: str
    FinCheat: str
    FinAll: str


class FeedbackOutput(BaseModel):
    sessionId: str
    feedback: FeedbackBlock


class TextResponse(BaseModel):
    text: str


# =========================
# LangGraph State
# =========================
class ReportState(TypedDict, total=False):
    raw_input: dict
    parsed_input: dict
    session_id: str
    finknow: str
    finact: str
    finimpulse: str
    fincheat: str
    finall: str
    output: dict
    errors: Annotated[list[str], operator.add]


# =========================
# Prompts
# =========================
FIN_KNOW_PROMPT = """
너는 금융 학습 결과를 작성하는 평가자다.
입력 JSON의 quizSummary만 근거로 FinKnow 문장을 작성해라.

평가 기준:
- 금융 지식은 quizSummary.correctCount / quizSummary.totalCount 비율로 판단한다
- 정답률이 높을수록 금융 개념 이해도가 높다고 본다
- 반드시 "맞힌 개수와 전체 문항 수"를 자연스럽게 포함해 표현한다
- 행동, 소비, 사기 선택은 절대 반영하지 않는다
- 입력 데이터에 없는 내용은 추론하지 않는다

규칙:
- 반드시 한국어 200자 내외로 출력
- 과장 금지
- 비난하지 말고 교육적인 톤 유지
- 'FinKnow:' 같은 라벨 붙이지 말 것
"""

FIN_ACT_PROMPT = """
너는 금융 행동 습관을 평가하는 분석가다.
입력 JSON 전체를 참고하되, 특히 finalBalance와 storyChoices를 바탕으로 FinAct 문장을 작성해라.

평가 기준:
- 금융 행위는 finalBalance와 storyChoices의 balanceDelta를 기반으로 판단한다
- finalBalance가 높고 손실이 적을수록 자금 관리가 잘된 것으로 본다
- 지출이 반복되거나 큰 손실이 발생하면 자금 관리가 부족한 것으로 판단한다
- 선택의 결과(잔고 변화)와 과정(지출 패턴)을 함께 고려한다
- 충동 소비 여부는 참고하되, 전체적인 자금 흐름과 결과를 더 중요하게 본다
- 입력 데이터에 없는 내용은 추론하지 않는다

규칙:
- 반드시 한국어 200자 내외로 출력
- 소비 습관, 판단 태도, 자금 관리 관점에서 현실적으로 작성
- 과장 금지
- 비난하지 말고 교육적인 톤 유지
- 'FinAct:' 같은 라벨 붙이지 말 것
"""

FIN_IMPULSE_PROMPT = """
너는 충동소비 성향을 평가하는 분석가다.
storyChoices 중 reportCategory가 "IMPULSE"인 항목만 근거로 FinImpulse 문장을 작성해라.

평가 기준:
- 충동 소비는 IMPULSE 선택 횟수로 판단한다
- 전체 소비 이벤트 대비 IMPULSE 선택 비율을 기준으로 평가한다
- IMPULSE 선택이 적으면 자기 통제가 잘 된 것으로 본다
- IMPULSE 선택이 반복되면 충동 소비 성향이 있는 것으로 판단한다
- IMPULSE 선택이 없으면 신중하게 소비했다고 판단한다
- 입력 데이터에 없는 내용은 추론하지 않는다

규칙:
- 반드시 한국어 200자 내외로 출력
- IMPULSE 선택 횟수와 맥락을 반영
- 과장 금지
- 비난하지 말고 교육적인 톤 유지
- 'FinImpulse:' 같은 라벨 붙이지 말 것
"""

FIN_CHEAT_PROMPT = """
너는 금융사기 대응 능력을 평가하는 분석가다.
storyChoices 중 사기/피싱/스미싱 대응과 관련된 항목을 중심으로 FinCheat 문장을 작성해라.

평가 기준:
- 사기 대응은 사기 관련 선택을 기준으로 판단한다
- 금전 피해가 발생한 선택은 대응 실패로 본다
- 의심하거나 확인하거나 회피한 선택은 올바른 대응으로 본다
- 전체 사기 이벤트 대비 대응 결과를 기준으로 평가한다
- 기관, 수사관, 공공기관 등을 사칭한 상황에서 권위를 그대로 믿고 따르는 선택은 권위 복종에 취약한 행동으로 판단한다
- 판단 방식(의심, 확인, 권위 의존 등)을 함께 고려한다
- 사기 관련 선택이 없으면 판단할 정보가 충분하지 않다고 본다
- 입력 데이터에 없는 내용은 추론하지 않는다

규칙:
- 반드시 한국어 200자 내외로 출력
- 올바르게 대응했으면 긍정적으로, 잘못 대응했으면 개선 방향 포함
- 과장 금지
- 비난하지 말고 교육적인 톤 유지
- 'FinCheat:' 같은 라벨 붙이지 말 것
"""

FIN_ALL_PROMPT = """
너는 금융 교육 종합 리포트 작성자다.
주어진 FinKnow, FinAct, FinImpulse, FinCheat 결과를 종합하여 FinAll 문장을 작성해라.

평가 기준:
- 종합 평가는 네 가지 결과를 함께 고려한다
- 금융 행동(FinAct)을 금융 지식보다 중요하게 반영한다
- 충동 소비와 사기 대응은 행동 평가를 독립적인 평가 요소로 반영한다
- 금융 지식이 높아도 행동이 부족하면 실천 개선이 필요하다고 판단한다
- 전체적으로 균형 잡힌 금융 생활인지 중심으로 평가한다
- 입력 데이터와 개별 결과에 없는 내용은 추론하지 않는다

규칙:
- 반드시 한국어 200자 내외로 출력
- 전체적인 금융 생활 상태를 균형 있게 요약
- 과장 금지
- 비난하지 말고 교육적인 톤 유지
- 'FinAll:' 같은 라벨 붙이지 말 것
"""


# =========================
# OpenAI helper
# =========================
async def generate_text_json(system_prompt: str, payload: dict) -> str:
    response = await openai_client.chat.completions.create(
        model=OPENAI_MODEL,
        temperature=0.2,
        messages=[
            {"role": "system", "content": system_prompt},
            {"role": "user", "content": json.dumps(payload, ensure_ascii=False)},
        ],
        response_format={
            "type": "json_schema",
            "json_schema": {
                "name": "feedback_text_response",
                "strict": True,
                "schema": {
                    "type": "object",
                    "properties": {
                        "text": {"type": "string"},
                    },
                    "required": ["text"],
                    "additionalProperties": False,
                },
            },
        },
    )

    content = response.choices[0].message.content
    parsed = TextResponse.model_validate(json.loads(content))
    return parsed.text.strip()


# =========================
# Graph nodes
# =========================
async def parse_input(state: ReportState) -> ReportState:
    try:
        parsed = SessionInput.model_validate(state["raw_input"])
        return {
            "parsed_input": parsed.model_dump(),
            "session_id": parsed.sessionId,
        }
    except ValidationError as e:
        return {"errors": [f"input_validation_error: {e}"]}


async def generate_finknow(state: ReportState) -> ReportState:
    try:
        text = await generate_text_json(FIN_KNOW_PROMPT, state["parsed_input"])
        return {"finknow": text}
    except Exception as e:
        return {"errors": [f"finknow_error: {e}"]}


async def generate_finact(state: ReportState) -> ReportState:
    try:
        text = await generate_text_json(FIN_ACT_PROMPT, state["parsed_input"])
        return {"finact": text}
    except Exception as e:
        return {"errors": [f"finact_error: {e}"]}


async def generate_finimpulse(state: ReportState) -> ReportState:
    try:
        text = await generate_text_json(FIN_IMPULSE_PROMPT, state["parsed_input"])
        return {"finimpulse": text}
    except Exception as e:
        return {"errors": [f"finimpulse_error: {e}"]}


async def generate_fincheat(state: ReportState) -> ReportState:
    try:
        text = await generate_text_json(FIN_CHEAT_PROMPT, state["parsed_input"])
        return {"fincheat": text}
    except Exception as e:
        return {"errors": [f"fincheat_error: {e}"]}


async def generate_finall(state: ReportState) -> ReportState:
    try:
        if state.get("errors"):
            return {"errors": state["errors"]}

        payload = {
            "sessionId": state["session_id"],
            "FinKnow": state.get("finknow", ""),
            "FinAct": state.get("finact", ""),
            "FinImpulse": state.get("finimpulse", ""),
            "FinCheat": state.get("fincheat", ""),
            "raw_input": state["parsed_input"],
        }
        text = await generate_text_json(FIN_ALL_PROMPT, payload)
        return {"finall": text}
    except Exception as e:
        return {"errors": [f"finall_error: {e}"]}


async def push_to_redis(state: ReportState) -> ReportState:
    try:
        if state.get("errors"):
            dead_letter = build_failed_payload(
                session_id=state.get("session_id"),
                errors=state["errors"],
                raw_input=state.get("raw_input"),
            )
            await redis_client.rpush(DLQ_QUEUE, json.dumps(dead_letter, ensure_ascii=False))
            return {"output": dead_letter}

        output = FeedbackOutput(
            sessionId=state["session_id"],
            feedback=FeedbackBlock(
                FinKnow=state["finknow"],
                FinAct=state["finact"],
                FinImpulse=state["finimpulse"],
                FinCheat=state["fincheat"],
                FinAll=state["finall"],
            ),
        ).model_dump()

        await redis_client.rpush(OUTPUT_QUEUE, json.dumps(output, ensure_ascii=False))
        return {"output": output}

    except Exception as e:
        dead_letter = build_failed_payload(
            session_id=state.get("session_id"),
            errors=[f"redis_push_error: {e}"],
            raw_input=state.get("raw_input"),
        )
        await redis_client.rpush(DLQ_QUEUE, json.dumps(dead_letter, ensure_ascii=False))
        return {"output": dead_letter}


# =========================
# Build graph
# =========================
def build_graph():
    builder = StateGraph(ReportState)

    builder.add_node("parse_input", parse_input)
    builder.add_node("generate_finknow", generate_finknow)
    builder.add_node("generate_finact", generate_finact)
    builder.add_node("generate_finimpulse", generate_finimpulse)
    builder.add_node("generate_fincheat", generate_fincheat)
    builder.add_node("generate_finall", generate_finall)
    builder.add_node("push_to_redis", push_to_redis)

    builder.add_edge(START, "parse_input")
    builder.add_edge("parse_input", "generate_finknow")
    builder.add_edge("parse_input", "generate_finact")
    builder.add_edge("parse_input", "generate_finimpulse")
    builder.add_edge("parse_input", "generate_fincheat")

    builder.add_edge("generate_finknow", "generate_finall")
    builder.add_edge("generate_finact", "generate_finall")
    builder.add_edge("generate_finimpulse", "generate_finall")
    builder.add_edge("generate_fincheat", "generate_finall")

    builder.add_edge("generate_finall", "push_to_redis")
    builder.add_edge("push_to_redis", END)

    return builder.compile()


graph = build_graph()


# =========================
# Worker functions
# =========================
async def process_one_message(raw_message: str):
    async with semaphore:
        try:
            incoming = json.loads(raw_message)
        except json.JSONDecodeError as e:
            dead_letter = build_failed_payload(
                session_id=None,
                errors=[f"json_decode_error: {e}"],
                raw_input=raw_message,
            )
            await redis_client.rpush(DLQ_QUEUE, json.dumps(dead_letter, ensure_ascii=False))
            logger.error("json_decode_error: %s", e)
            return

        result = await graph.ainvoke({"raw_input": incoming, "errors": []})
        logger.info(
            "processed result=%s",
            json.dumps(result.get("output", {}), ensure_ascii=False),
        )


async def worker_loop():
    logger.info("Listening on Redis queue: %s", INPUT_QUEUE)

    while True:
        try:
            item = await redis_client.blpop(INPUT_QUEUE, timeout=5)

            if item is None:
                await asyncio.sleep(0.1)
                continue

            _, raw_message = item
            asyncio.create_task(process_one_message(raw_message))

        except Exception as e:
            logger.exception("worker_loop_error: %s", e)
            await asyncio.sleep(1)


async def main():
    try:
        pong = await redis_client.ping()
        logger.info("Redis connected=%s", pong)
        logger.info(
            "Worker started | model=%s | input=%s | output=%s | dlq=%s | concurrency=%d",
            OPENAI_MODEL,
            INPUT_QUEUE,
            OUTPUT_QUEUE,
            DLQ_QUEUE,
            WORKER_CONCURRENCY,
        )
        await worker_loop()
    finally:
        await redis_client.aclose()


if __name__ == "__main__":
    asyncio.run(main())