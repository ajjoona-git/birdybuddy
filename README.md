# 허수아비

> 데이터 기반 조류 충돌(Bird-Strike) 예방 시스템

공항 활주로 주변의 CCTV·레이더·기상 데이터를 통합하여 실시간 조류 탐지 경보와 장기 패턴 분석을 제공합니다.


## 배경

| 항목 | 내용 |
|---|---|
| 사고 추이 | 2020년 189건 → 2024년 371건 (약 2배 증가) |
| 기존 대응 | BAT팀 24시간 육안 순찰, 총기·음파퇴치 차량 |
| 한계 | 사각지대 발생, 데이터 축적·분석 체계 부재 |
| 타겟 공항 | 서산공항 (IATA: HMY / ICAO: RKTP) |


## 기술 스택

| 영역 | 기술 |
|---|---|
| Frontend | React, TypeScript |
| Backend | Spring Boot, FastAPI |
| Message Queue | Apache Kafka |
| Batch Processing | Apache Spark |
| Storage | PostgreSQL · HDFS · MinIO |
| AI/CV | YOLO |
| 데이터 소스 | CCTV 영상, 레이더 로그, 기상청 API |

## eOe 팀원 소개

| 강한결 | 김혜원 | 나정현 | 박준아(팀장) | 방인규 | 정환승 |
|:---:|:---:|:---:|:---:|:---:|:---:|
| BE | FE | BE | Infra | AI | BE |


## 주요 기능

### 실시간 모니터링
```
CCTV 스트림 → YOLO Worker(FastAPI) → Kafka → Spring Boot API → WebSocket/SSE → 대시보드
```

- **이벤트 3단계 분류**: L1 탐지 / L2 주의 / L3 경보(출동 권장)
- **2D 지도 시각화**: 레이더 탐지점 표시 (극좌표 → 평면 변환, 고도별 색상 구분)
- **이벤트 카드**: 발생 시각, 위험 등급, 위치, 레이더 근거, CCTV 크롭 이미지
- **선택적 CCTV 스트리밍**: 사용자가 선택한 카메라만 실시간 스트림 제공

### 장기 분석
```
이벤트 로그 → HDFS (날짜 파티셔닝) → Spark 배치 (일/주/월 집계) → Spring Boot API → 분석 대시보드
```

- 일/주/월 단위 출현 빈도·시간대·구역별 집계
- 레이더 밀집도 히트맵
- CCTV 설치 위치 개선 제안
- 공항 반경 20~30km 내 도래지·계절 조류 정보


## 프로젝트 구조

```
S14P21A206/
├── frontend/              # React + TypeScript
├── backend/               # Spring Boot API (Kafka 구독, REST, SSE)
├── ai/                    # FastAPI + YOLO — 실시간 조류 탐지 (PyTorch)
├── mock_edge/             # 가상 엣지 센서 — CCTV·레이더 실시간 데이터 시뮬레이터
├── data_pipeline/         # PySpark 배치 잡 — 장기 집계·히트맵 생성
└── infra/
    ├── ec2-data/
    │   └── docker-compose.yml   # EC2 #1: mock_edge, ai, media_proxy, kafka, spark, hadoop
    └── ec2-app/
        └── docker-compose.yml   # EC2 #2: frontend, backend, minio, postgresql
```


## Git 컨벤션

### 브랜치 전략

```
main  ── 프로덕션 배포 (직접 푸시 불가, dev → PR 필수)
  └── dev  ── 스테이징 통합 (직접 푸시 불가, feat/* → PR 필수)
        └── feat/S14P21A206-{이슈번호}
```

`feat/*` → MR → `dev` (CI 통과 시 머지) → QA → MR → `main` (프로덕션 배포)

작업 완료된 `feat/` 브랜치는 머지 후 삭제합니다.

### 커밋 메시지

```
type(scope): 작업 내용 #S14P21A206-{이슈번호}
```

| type | 설명 |
|---|---|
| `feat` | 새로운 기능 추가 |
| `fix` | 버그 수정 |
| `docs` | 문서 수정 |
| `refactor` | 리팩토링 (기능 변화 없음) |
| `deploy` | 배포 관련 설정 수정 |
| `chore` | 빌드, 패키지, 자잘한 설정 수정 |
| `remove` | 불필요한 파일·코드 삭제 |
| `test` | 테스트 코드 추가·수정 |

**scope** (수정된 최상위 디렉토리): `fe` · `be` · `ai` · `mock` · `data` · `infra` · `all`
