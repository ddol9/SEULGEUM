FROM python:3.10-slim

WORKDIR /app

# 시스템 패키지 설치
RUN apt-get update && apt-get install -y \
    git \
    build-essential \
    && rm -rf /var/lib/apt/lists/*

# 패키지 설치 (서비스용만)
COPY requirements.txt .
RUN pip install --upgrade pip && \
    pip install openai langgraph redis python-dotenv pydantic

COPY . .

CMD ["python", "ai_report_worker.py"]