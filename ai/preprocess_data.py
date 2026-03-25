import json
import os
import random

# 설정
DATA_DIR = "c:\\Users\\SSAFY\\Desktop\\spec_pjt\\AI"
PREFIX = "cheat_data"
EXTENSION = ".txt"
OUTPUT_DIR = os.path.join(DATA_DIR, "data_jsonl")
OUTPUT_TRAIN = os.path.join(OUTPUT_DIR, "train.jsonl")
OUTPUT_VALID = os.path.join(OUTPUT_DIR, "valid.jsonl")
SPLIT_RATIO = 0.8  # Train 80%, Valid 20%

def main():
    merged_data = []
    
    # 1. 파일 읽기 및 병합
    for i in range(1, 11):
        filename = f"{PREFIX}{i}{EXTENSION}"
        filepath = os.path.join(DATA_DIR, filename)
        
        if not os.path.exists(filepath):
            print(f"Warning: File not found - {filepath}")
            continue
            
        with open(filepath, 'r', encoding='utf-8') as f:
            for line_no, line in enumerate(f, 1):
                line = line.strip()
                if not line:
                    continue
                merged_data.append((filepath, line_no, line))
                
    print(f"Total lines read: {len(merged_data)}")

    valid_data = []
    seen_contents = set()
    
    # 2. 유효성 검사 및 정제
    for filepath, line_no, line in merged_data:
        try:
            # 유효한 JSON 검사
            json_obj = json.loads(line)
        except json.JSONDecodeError:
            print(f"Error: Invalid JSON at {filepath}:{line_no}")
            continue
            
        if "messages" not in json_obj:
            print(f"Error: Missing 'messages' key at {filepath}:{line_no}")
            continue
            
        messages = json_obj["messages"]
        if not isinstance(messages, list):
             print(f"Error: 'messages' is not a list at {filepath}:{line_no}")
             continue
             
        is_valid = True
        dialog_text = ""
        for msg in messages:
            if "role" not in msg or "content" not in msg:
                 is_valid = False
                 print(f"Error: Missing 'role' or 'content' in message at {filepath}:{line_no}")
                 break
            
            # 결측치 확인
            if msg["content"] is None or msg["content"].strip() == "":
                is_valid = False
                break
                
            dialog_text += msg["role"] + ":" + msg["content"] + "|"
            
        if not is_valid:
            continue
            
        # 3. 중복 검사
        if dialog_text in seen_contents:
            # print(f"Info: Removed duplicate dialog found starting at {filepath}:{line_no}")
            continue
            
        seen_contents.add(dialog_text)
        valid_data.append(json_obj)

    print(f"Total valid and unique records: {len(valid_data)}")
    
    if len(valid_data) == 0:
        print("No valid data found. Exiting.")
        return

    # 4. 데이터 분할
    random.seed(42)  # 재현성을 위한 시드
    random.shuffle(valid_data)
    
    split_index = int(len(valid_data) * SPLIT_RATIO)
    train_data = valid_data[:split_index]
    valid_data_split = valid_data[split_index:]
    
    print(f"Split ratio -> Train datasets: {len(train_data)}, Valid datasets: {len(valid_data_split)}")
    
    # 5. 디렉토리 생성 및 저장
    os.makedirs(OUTPUT_DIR, exist_ok=True)
    with open(OUTPUT_TRAIN, 'w', encoding='utf-8') as f:
        for item in train_data:
            f.write(json.dumps(item, ensure_ascii=False) + "\n")
            
    with open(OUTPUT_VALID, 'w', encoding='utf-8') as f:
        for item in valid_data_split:
            f.write(json.dumps(item, ensure_ascii=False) + "\n")

    print(f"Successfully saved to:\n- {OUTPUT_TRAIN}\n- {OUTPUT_VALID}")

if __name__ == "__main__":
    main()
