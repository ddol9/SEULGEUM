import os
import json
import glob
from pathlib import Path

# 설정
DATA_DIR = "c:\\Users\\SSAFY\\Desktop\\spec_pjt\\AI"
EMPATHY_DIR = os.path.join(DATA_DIR, "046.공감형 대화", "01-1.정식개방데이터")
OUTPUT_DIR = os.path.join(DATA_DIR, "data_jsonl")
OUTPUT_TRAIN = os.path.join(OUTPUT_DIR, "train.jsonl")
OUTPUT_VALID = os.path.join(OUTPUT_DIR, "valid.jsonl")

def convert_empathy_file(filepath):
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            data = json.load(f)
            
        relation = data.get('info', {}).get('relation', '알 수 없는 관계')
        utterances = data.get('utterances', [])
        
        system_content = f"{relation}에 따른 적절한 말투와 내용을 사용하여 대화를 이어가세요."
        
        messages = [{"role": "system", "content": system_content}]
        
        for utterance in utterances:
            # speaker -> user, listener -> assistant
            role_map = {
                "speaker": "assistant",
                "listener": "user"
            }
            original_role = utterance.get("role")
            new_role = role_map.get(original_role)
            text = utterance.get("text")
            
            if new_role and text:
                messages.append({
                    "role": new_role,
                    "content": text
                })
                
        # 유효성 검사: 시스템 프롬프트 외에 대화가 존재하는지, 마지막 턴이 잘 마무리되었는지
        if len(messages) > 1:
            return {"messages": messages}
        else:
            return None
    except Exception as e:
        print(f"Error reading {filepath}: {e}")
        return None

def process_directory(base_dir, split_type, output_file):
    print(f"\nProcessing {split_type} dataset...")
    search_pattern = os.path.join(base_dir, split_type, "02.라벨링데이터", "**", "*.json")
    json_files = glob.glob(search_pattern, recursive=True)
    
    print(f"Found {len(json_files)} JSON files in {split_type}.")
    
    valid_records = []
    
    for file_path in json_files:
        converted = convert_empathy_file(file_path)
        if converted:
            valid_records.append(converted)
            
    if valid_records:
        print(f"Successfully converted {len(valid_records)} dialogs.")
        # 파일 업데이트 (Append 모드)
        with open(output_file, 'a', encoding='utf-8') as f:
            for record in valid_records:
                f.write(json.dumps(record, ensure_ascii=False) + "\n")
        print(f"Appended {len(valid_records)} records to {output_file}")
    else:
        print("No valid records found to append.")


def main():
    if not os.path.exists(OUTPUT_DIR):
        print("Error: data_jsonl directory not found. Please run the first preprocessing script to generate it.")
        return
        
    # Training 데이터 -> train.jsonl (append)
    process_directory(EMPATHY_DIR, "Training", OUTPUT_TRAIN)
    
    # Validation 데이터 -> valid.jsonl (append)
    process_directory(EMPATHY_DIR, "Validation", OUTPUT_VALID)

if __name__ == "__main__":
    main()
