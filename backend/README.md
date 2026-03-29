# Backend - 허수아비 (Scarecrow)

공항 조류 충돌 방지 모니터링 시스템의 백엔드입니다. CCTV 영상 분석 및 레이더 탐지 결과를 수신하고, 실시간 SSE 스트리밍과 장기 통계 API를 제공합니다.

---

## 기술 스택

| 분류 | 기술 |
|------|------|
| 프레임워크 | Spring Boot 3.4.3, Java 21 |
| 빌드 도구 | Gradle 8.12 (Kotlin DSL) |
| 데이터베이스 | PostgreSQL (운영), H2 (테스트) |
| ORM | Spring Data JPA / Hibernate |
| 메시지 큐 | Apache Kafka 4.2.0 |
| 오브젝트 스토리지 | MinIO (S3 호환) |
| 외부 API | KMA API Hub (기상청 AMOS/METAR) |
| 실시간 통신 | SSE (Server-Sent Events) |
| 컨테이너 | Docker (Multi-stage), Java 21 Virtual Threads |

---

## 프로젝트 구조

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/birdybuddy/
│   │   │   ├── BirdybuddyApplication.java    # 앱 엔트리포인트
│   │   │   ├── common/                       # 공통 유틸리티
│   │   │   │   ├── ApiResponse.java          # 공통 응답 래퍼
│   │   │   │   └── StatusController.java     # 헬스체크 엔드포인트
│   │   │   ├── config/                       # 인프라 설정
│   │   │   │   ├── KafkaConsumerConfig.java  # Kafka Consumer 팩토리
│   │   │   │   ├── MinioConfig.java          # MinIO 클라이언트 빈
│   │   │   │   ├── StorageService.java       # S3/MinIO 스토리지 래퍼
│   │   │   │   └── WebConfig.java            # CORS 설정
│   │   │   ├── domain/
│   │   │   │   ├── airport/                  # 공항·카메라 메타데이터
│   │   │   │   ├── cctv/                     # CCTV 프레임 수집 및 탐지
│   │   │   │   ├── radar/                    # 레이더 히트맵 분석
│   │   │   │   ├── analytics/                # 시계열 통계 (차트 데이터)
│   │   │   │   ├── weather/                  # 기상청 API 연동
│   │   │   │   └── metarprobe/               # METAR 관측 프로브
│   │   │   ├── kafka/                        # Kafka 이벤트 컨슈머
│   │   │   │   ├── VideoEventConsumer.java   # CCTV 탐지 이벤트 처리
│   │   │   │   ├── RadarEventConsumer.java   # 레이더 이벤트 처리
│   │   │   │   └── dto/                      # Kafka 메시지 DTO
│   │   │   └── sse/                          # SSE 실시간 브로드캐스트
│   │   │       ├── SseController.java
│   │   │       ├── SseService.java
│   │   │       └── dto/
│   │   └── resources/
│   │       └── application.yml               # 운영 환경 설정
│   └── test/
│       ├── java/                             # 단위·통합 테스트
│       └── resources/
│           └── application.yml               # 테스트 환경 설정 (H2)
├── .env.example                              # 환경 변수 템플릿
├── Dockerfile                                # 멀티스테이지 Docker 빌드
├── build.gradle.kts                          # Gradle 빌드 설정
└── settings.gradle.kts
```

---

## 도메인 구조

각 도메인은 `entity → repository → service → controller → dto` 계층 구조를 따릅니다.

| 도메인 | 역할 |
|--------|------|
| `airport` | 공항·카메라 메타데이터 관리 |
| `cctv` | CCTV 프레임 수집, 조류 탐지 결과 저장 및 조회 |
| `radar` | 레이더 히트맵 집계 데이터 조회 |
| `analytics` | YEAR/MONTH/DAY/HOUR 단위 시계열 통계 |
| `weather` | 기상청 AMOS/METAR 데이터 연동 (60분 캐시) |
| `metarprobe` | METAR 관측 프로브 |

---

## API 엔드포인트

### CCTV

| 메서드 | 경로 | 설명 |
|--------|------|------|
| `GET` | `/api/cctv/short/logs?cctvId={id}&limit={n}` | 최근 탐지 로그 조회 |
| `GET` | `/api/cctv/short/map` | 현재 지도 상태 (탐지 수 포함) |
| `GET` | `/api/cctv/long/trends?period={YEAR\|MONTH\|DAY\|HOUR}` | 기간별 탐지 통계 |
| `GET` | `/api/cctv/long/angle` | 카메라 각도 분석 인사이트 |

### 레이더

| 메서드 | 경로 | 설명 |
|--------|------|------|
| `GET` | `/api/radar/long/trends?period={YEAR\|MONTH\|DAY\|HOUR}` | 기간별 레이더 통계 |
| `GET` | `/api/radar/long/heatmap?period={type}&height={d}` | 고도별 히트맵 데이터 |

### SSE / 기타

| 메서드 | 경로 | 설명 |
|--------|------|------|
| `GET` | `/api/sse/subscribe` | SSE 실시간 구독 |
| `GET` | `/api/metar-probe/**` | METAR 관측 프로브 |
| `GET` | `/status` | 헬스체크 |

---

## 데이터 흐름

```
외부 시스템 (ML 모델, 레이더 프로세서)
    │
    ▼ Kafka Topics
    ├─ bird.detection          ← CCTV 조류 탐지 결과
    └─ radar.transformed       ← 레이더 트랙 데이터
    │
    ▼ Kafka Consumers
    ├─ VideoEventConsumer      → DB 저장 확인 후 SSE 알림 발송
    └─ RadarEventConsumer      → SSE 실시간 레이더 업데이트 브로드캐스트
    │
    ▼ SSE
    └─ 연결된 프론트엔드 클라이언트
```

---

## 시작하기

### 사전 요구 사항

- Java 21 이상
- Docker (PostgreSQL, Kafka, MinIO 실행용)

### 환경 변수 설정

```bash
cp .env.example .env
```

`.env` 파일을 열고 환경에 맞게 수정합니다.

```env
# PostgreSQL
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=birdybuddy
POSTGRES_USER=...
POSTGRES_PASSWORD=...

# MinIO
MINIO_ENDPOINT=http://localhost:9000
MINIO_ACCESS_KEY=...
MINIO_SECRET_KEY=...
MINIO_BUCKET=...

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# KMA API Hub (기상청)
KMA_API_HUB_AUTH_KEY=...

TZ=Asia/Seoul
```

### 빌드 및 실행

```bash
# 빌드
./gradlew build

# 실행
./gradlew bootRun
```

서버가 `http://localhost:8080` 에서 시작됩니다.

### 테스트

```bash
./gradlew test
```

테스트 환경은 H2 인메모리 DB를 사용하며, Kafka 리스너는 자동 비활성화됩니다.

---

## 빌드 및 배포

### Docker를 이용한 배포

```bash
# 이미지 빌드
docker build -t scarecrow-backend .

# 컨테이너 실행
docker run -p 8080:8080 --env-file .env scarecrow-backend
```

Dockerfile은 멀티스테이지 빌드로 구성됩니다.
- **Build Stage**: `gradle:8.12-jdk21` → JAR 생성
- **Runtime Stage**: `eclipse-temurin:21-jre` → JAR 실행

---

## 주요 설계 특징

- **이벤트 기반 아키텍처**: Kafka를 통해 ML 파이프라인과 느슨하게 결합
- **실시간 SSE**: WebSocket 없이 SSE로 클라이언트에 실시간 탐지 알림 전달
- **탄력적 인제스트 조회**: 프레임 DB 저장 완료까지 최대 20회 재시도 (250ms 간격)
- **날씨 데이터 캐싱**: KMA API 응답을 60분 TTL로 캐시, 갱신 실패 시 스테일 데이터 유지
- **Virtual Threads**: Java 21 가상 스레드 활성화로 I/O 처리 성능 향상
- **다중 집계 단위**: YEAR/MONTH/DAY/HOUR 단위 통계를 별도 집계 테이블로 관리
