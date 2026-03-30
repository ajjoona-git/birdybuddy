# 허수아비(BirdyBuddy)

> 데이터 기반 공항 조류 충돌 대응 및 모니터링 시스템

허수아비는 공항 주변의 CCTV, 레이더, 기상 데이터를 연결해 조류 활동을 실시간으로 모니터링하고, 장기 통계 분석까지 제공하는 프로젝트입니다.  
실시간 상황 인지와 장기 데이터 분석을 함께 다루며, 조류 충돌 대응에 필요한 운영 판단을 돕는 것을 목표로 합니다.

세부 구현과 실행 방법은 각 디렉토리의 `README.md`에서 확인할 수 있습니다.

## 배경

조류 충돌은 공항 운영과 항공 안전에 직접적인 영향을 주는 문제입니다.  
기존 대응은 인력 중심 관제나 단일 센서 기반 대응에 의존하는 경우가 많아, 실시간 상황을 통합적으로 파악하고 장기적으로 분석하는 데 한계가 있습니다.

허수아비는 다음 문제의식에서 출발했습니다.

- CCTV, 레이더, 기상 정보가 분리되어 있어 한 화면에서 상황을 파악하기 어렵다.
- 실시간 탐지뿐 아니라 누적 데이터 기반의 분석과 개선 근거가 필요하다.
- 운영자가 즉시 확인할 수 있는 단기 모니터링과, 추세를 볼 수 있는 장기 분석이 함께 필요하다.

이를 위해 허수아비는 실시간 탐지 파이프라인과 장기 분석 파이프라인을 함께 구성해, 공항 주변 조류 활동을 더 입체적으로 이해할 수 있도록 설계되었습니다.

## 팀 소개

허수아비는 SSAFY 특화 프로젝트 eOe 팀(A206)이 수행한 프로젝트입니다.  
프론트엔드, 백엔드, AI, 데이터 파이프라인, 인프라 영역을 분리해 협업했으며, 하나의 모니터링 서비스 안에서 각 레이어가 유기적으로 연결되도록 구성했습니다.

| 강한결 | 김혜원 | 나정현 | 박준아(팀장) | 방인규 | 정환승 |
|:---:|:---:|:---:|:---:|:---:|:---:|
| BE | FE | BE | Infra | AI | BE |

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| Frontend | React, TypeScript, Vite, Zustand, MUI, Tailwind CSS |
| Backend | Spring Boot, Java 21, Spring Data JPA, SSE |
| AI | Python, YOLO, TFLite, OpenCV |
| Data Pipeline | PySpark, Kafka, HDFS, PostgreSQL |
| Infra | Docker, Docker Compose, Nginx, MinIO |
| Streaming / Messaging | Apache Kafka, MediaMTX |

## 주요 기능

### 실시간 모니터링

- CCTV 스트림 기반 조류 탐지 결과를 실시간으로 확인할 수 있습니다.  
  우측 패널에서 이벤트 로그도 함께 확인할 수 있습니다.

![실시간 CCTV 모니터링](./docs/readme-images/realtime-CCTV.gif)

- 레이더 데이터를 실시간으로 시각화해 조류 위치 변화를 빠르게 파악할 수 있습니다.

![실시간 레이더 시각화](./docs/readme-images/realtime-Radar.gif)

- 탐지 이벤트 발생 시 운영자가 즉시 확인할 수 있는 경고 흐름을 제공합니다.

![실시간 이벤트 알림](./docs/readme-images/realtime-Event.gif)

### 장기 통계 분석

- CCTV와 레이더 데이터를 기간별로 집계해 추세를 확인할 수 있습니다.
- 레이더 위치 데이터를 기반으로 히트맵을 생성해 조류 활동 분포를 분석할 수 있습니다.
- 누적 데이터를 바탕으로 운영 개선이나 배치 판단에 활용할 수 있는 근거를 제공합니다.

![장기 통계 분석 화면](./docs/readme-images/longterm.gif)

### 통합 데이터 파이프라인

- 실시간 탐지 이벤트를 저장하고 후속 분석에 활용할 수 있도록 적재합니다.
- 스트리밍 처리와 배치 처리를 분리해 실시간성와 분석성을 함께 확보합니다.
- Mock 데이터와 실제 서비스 구조를 유사하게 맞춰 개발 및 검증 흐름을 지원합니다.

## 프로젝트 구조

```text
S14P21A206/
├─ frontend/        # 실시간 모니터링과 장기 분석을 제공하는 사용자 화면
├─ backend/         # REST API, SSE, 도메인 로직을 담당하는 애플리케이션 서버
├─ ai/              # CCTV RTSP 스트림을 받아 조류를 탐지하는 추론 워커
├─ data-pipeline/   # 이벤트 적재, 스트리밍 처리, 장기 배치 집계를 담당하는 파이프라인
├─ mock-cctv/       # 테스트용 CCTV 영상 파일을 RTSP 스트림처럼 송출하는 시뮬레이터
├─ mock-radar/      # 테스트용 레이더 CSV를 Kafka 이벤트처럼 재생하는 시뮬레이터
├─ infra/           # Docker Compose 기반 배포 및 운영 인프라 구성
└─ docs/            # 발표 자료, README용 리소스, 기타 문서
```

각 디렉토리의 상세 역할은 아래 문서에서 확인할 수 있습니다.

- `frontend`: [`frontend/README.md`](./frontend/README.md)
- `backend`: [`backend/README.md`](./backend/README.md)
- `ai`: [`ai/README.md`](./ai/README.md)
- `data-pipeline`: [`data-pipeline/README.md`](./data-pipeline/README.md)
- `mock-cctv`: [`mock-cctv/README.md`](./mock-cctv/README.md)
- `mock-radar`: [`mock-radar/README.md`](./mock-radar/README.md)
- `infra`: [`infra/README.md`](./infra/README.md)
