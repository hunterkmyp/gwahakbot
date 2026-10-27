# 과학봇 (gwahakbot)

유치부~초6 아이를 위한 실험 중심 과학 학습 안드로이드 앱. 지금은 **개발 전 준비 단계**(기획·데이터 완료, 앱 코드 없음).

| 폴더 | 내용 |
|---|---|
| `docs/` | 기획서, 문제점과 수정, 데이터 구조, 1단계 개발 계획, 이미지 규칙, 문항 검증 보고서 |
| `data/` | 앱에 그대로 넣는 JSON (문항 3,182, 캐릭터 10, 대사 2,100줄, 설정) |
| `tools/` | 데이터를 만들고 검사하는 파이썬 도구, 대사 원본, 문항 원본 |
| `CLAUDE.md` | 서버 PC의 Claude Code가 지킬 규칙 |

다음 할 일: 서버 PC에 Android Studio와 Claude Code를 설치하고 이 폴더를 연 뒤 `docs/03_1단계_개발계획.md` 1번부터.

참고: `tools/pipeline/`의 문항 생성 스크립트는 클라우드 작업 공간 경로(/home/claude/...)로 작성되어 있습니다. PC에서 문항을 다시 만들 때 Claude Code가 경로를 이 폴더 기준으로 바꿉니다. 앱 데이터만 다시 만들 때는 `tools/make_app_data.py`에 `tools/pipeline/question_bank_kids_v3.json`을 넣으면 됩니다.
