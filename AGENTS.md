# 허수아비 - 데이터 기반 조류 충돌(Bird-Strike) 예방 시스템

## 0. 버드스트라이크 개요

| 항목           | 내용                                                         |
| -------------- | ------------------------------------------------------------ |
| 프로젝트명     | 허수아비 (데이터 기반 조류 충돌 예방 시스템)                 |
| 목적           | 공항 활주로 주변 조류 탐지 및 충돌(Bird-Strike) 예방         |
| 핵심 문제      | 공항 조류 대응이 인력 중심 육안 관찰에 의존                  |
| 사고 증가      | 2020년 189건 → 2024년 371건 (약 2배 증가)                    |
| 기존 대응 방식 | BAT팀 24시간 순찰, 총기 및 음파 퇴치 차량 사용               |
| 한계           | 데이터 축적·분석 체계 부재, 단기 대응 중심                   |
| 해결 방향      | 레이더·CCTV·기상 데이터를 활용한 실시간 탐지 + 장기 패턴 분석 |

**정의**: 비행 중인 항공기가 조류와 물리적으로 충돌하는 현상

**특징**

- 주로 이착륙과 같은 비교적 낮은 고도에서 발생할 확률이 높음
- 철새 이동 시기에 발생 위험 증가
- 엔진 흡입(ingestion) 시 엔진 정지(Flame out) 및 심각한 기체 손상 유발

⇒ 조류 충돌은 항공기의 구조적 손상, 엔진 고장 등 항공기 안전에 위험을 초래하며, 특히 새가 항공기 엔진에 들어가게 되면 항공기를 추락시킬 만큼 그 위험성이 매우 큼

## 1. 기획배경 및 필요성

- **정의:** 항공기 이착륙 등 비교적 낮은 고도에서 조류와 항공기가 물리적으로 충돌하는 '버드스트라이크(Bird-Strike)' 현상을 예방하기 위한 데이터 기반 모니터링 및 분석 시스템입니다.
- **추진 배경:**
  - **사고 급증:** 야생동물 서식지 감소로 공항 주변 녹지대로 이동하는 조류 개체가 증가하며, 2020년 189건에서 2024년 371건으로 사고가 약 2배 급증(발생률 20% 이상 증가)했습니다.
  - **기존 체계의 한계 (인천공항 사례):** 현재는 4개 조(조당 12명)가 24시간 교대 근무하며 육안 확인 후 총기나 음파퇴치차량(국내 1대)을 사용하는 인력 중심 운영에 의존하고 있습니다.
  - **데이터 분석 부재:** 단기적·국지적 대응에 국한되어 있으며, 누적된 출현 패턴이나 서식지 등에 대한 종합적 데이터 분석이 불가능한 상황입니다.

### **가. 항공기 조류 충돌(Bird-Strike) 사고의 급격한 증가**

- **발생 건수 및 발생률의 동반 상승(20~24년 기준)**
  - 발생건수: ('20년) 189건 → ('24년) 371건으로 **약 2배 급증**
  - 발생률: 운항당 사고건수 **20% 이상 증가**
- 증가 원인 : 야생동물 서식지 감소로 인해 공항 근처 녹지대로 이동

### **나. 기존 관리 체계의 한계**

- **인력 중심의 가시거리 기반 대응:** 현재는 담당자의 육안 확인 후 총기/퇴치기를 사용하는 **사후적 방식**에 의존함.
- **통합된 데이터 분석 부재:** 현재 공항의 조류관리 활동은 **단기적·국지적 대응**에 국한되며 공항 주변의 **지속 축적된 조류 데이터**(서식지, 행동 패턴 등)및 **종합적 분석이 미흡**한 상황
- **예시: 인천공항**
  - 공항 내외부를 1/4로 나눠 4개조가 관리. 한 조에 12명씩 24시간 근무 체계
  - 관제탑과 실시간으로 통신하며 순찰·관리
  - 위협사격+음파퇴치차량(국내1대)
  - 새 뿐만 아니라 다른 야생동물(고라니, 개, 고양이)도 퇴치

## **2. 타겟 페르소나 및 요구사항**

| 페르소나                       | 역할             | 목표                  | Pain Point                          | Needs                   |
| ------------------------------ | ---------------- | --------------------- | ----------------------------------- | ----------------------- |
| **공항 조류 퇴치반(BAT) 팀장** | 조류 퇴치반 운영 | 활주로 조류 사전 차단 | 육안 의존, 사각지대, 반복 순찰 피로 | 실시간 위험 위치 파악   |
|                                |                  | 순찰 효율 개선        | 조류 출현 지점이 경험 기반          | 데이터 기반 인력 배치   |
| **공항 관제 운영팀 (관리자)**  | 공항 운영 관리   | 장기 위험도 관리      | 센서 데이터 과다로 판단 어려움      | 통합 관제 대시보드      |
|                                |                  | 예산 및 인력 최적화   | 장기 데이터 부족                    | 패턴 분석 기반 의사결정 |

- **페르소나 1: 공항 조류 퇴치반(BAT) 팀장**
  - **목표:** 활주로 내 조류 진입 사전 차단 및 순찰 효율 제고.
  - **Pain Points:** 육안 의존으로 인한 사각지대 발생, 단순 반복 순찰에 따른 피로도 증가, 조류 출현 지점에 대한 '감' 의존.
  - **Needs:** 실시간 정확한 위험 위치 파악 및 데이터 기반의 효율적인 인력 배치.
- **페르소나 2: 공항 관제 운영팀 (관리자)**
  - **목표:** 장기 위험도 관리 체계 구축 및 예산/인력 최적화.
  - **Pain Points:**
    - 다양한 센서·레이더·CCTV 데이터가 존재하지만 운영자가 빠르게 판단하기 어려울 정도로 자료가 많음
    - 실제 운영 현장에서는 조류 출현 시 즉각적인 경보 전달 체계가 부족
    - 조류 활동 데이터가 분산되어 있어 장기 위험도 분석 및 예산·인력 확보를 위한 객관적 근거가 부족
  - **Needs:**
    - 운영자가 조류 출현 상황을 즉시 인지할 수 있는 실시간 경보 시스템
    - 다수의 관측 데이터를 통합하여 직관적으로 제공하는 관제 지원
    - 축적된 데이터를 기반으로 장기 위험도 분석 및 예산/인력 의사결정을 지원하는 데이터 체계

## 3. 해결 방안

### **가. 서비스 타겟 및 페르소나**

- **핵심 타겟:** 공항 내 **조류 퇴치반(BAT, Bird Alert Team)** 및 **공항 관제 운영팀**
- **페르소나 1:** 공항 조류 퇴치반(Bird Alert Team) 팀장
  - **목표**: 활주로 내 조류 진입을 사전에 차단하여 항공기 이착륙 안전을 확보하고, 팀원의 순찰 효율을 높이는 것.
  - **통증 지점 (Pain Points)**:
    - 넓은 활주로를 육안과 쌍안경에만 의존해 감시하다 보니 사각지대 발생.
    - 단순 반복 순찰로 인해 정작 중요한 시점(일출·일몰 등)에 인력 피로도 상승.
    - 조류가 자주 나타나는 지점이 감으로만 파악되어 데이터 근거가 부족함.
  - **요구사항 (Needs): 실시간으로 정확한 위험 위치를 파악하고, 데이터 기반으로 효율적으로 인력을 배치하고 싶다.**
- **페르소나 2: 공항 운영 관리자 (관제 운영팀)**
  - **목표**: 축적된 데이터를 분석하여 연간 조류 관리 예산을 최적화하고, 효율적인 인력 배치 가이드라인 수립. 장기 위험도 관리 체계 구축.
  - **통증 지점 (Pain Points)**:
    - 조류 충돌 사고 발생 시 원인 분석을 위한 객관적인 로그 데이터 부족.
    - 조류 대응 데이터가 파편화되어 있어 분석이 어려움.
    - CCTV나 인력 증원을 요청할 객관적 근거가 없음.
  - **요구사항 (Needs): 조류 출현 데이터를 근거로 사고를 사전에 예방하고, 전략적인 인력·자원 운영 체계를 구축하고 싶다.**

### **나. 핵심 솔루션: 실시간 탐지와 장기 패턴 분석의 결합**

1. **실시간 스트리밍 탐지**
   - CCTV 및 레이더로부터 유입되는 대용량 데이터를 Kafka로 실시간 처리.
   - 조류 출현 감지 시 즉각적인 관제 알림을 송출하여 대응 골든타임 확보.
2. **데이터 기반 전략적 통찰**
   - 축적된 로그 데이터를 Hadoop 분산 환경에 저장하고 장기적 출현 패턴 분석.
   - **'고위험 시간대'**와 **'집중 발생 구역'**을 도출하여 데이터 중심의 예방 시나리오 구축.
3. **지능형 의사결정 지원**
   - 분석 결과를 시각화한 대시보드 제공 → 자원(cctv등) 배치 의사결정 지원

## 4. 기대 효과

### **가. 항공 안전성 및 운영 효율성 극대화**

- **사고 발생률 감소:** 사전 위험 예측을 통한 선제적 대응으로 조류 충돌 사고를 획기적으로 감축하여 항공기 파손 및 인명 피해 예방.
- **관리 비용 최적화:** '선택과 집중' 전략에 따라 고위험 구역/시간대에 인력을 집중 배치함으로써 불필요한 순찰 비용 절감.

### **나. 데이터 기반의 스마트 공항 관리 체계 확립**

- **범용적 디지털 시스템 확보:** 조류 관리 시스템 구축이 미흡한 타 공항에도 쉽게 도입 가능한 표준 모델 제시
- **기술적 확장성:** 실시간 스트리밍(Kafka)과 장기적 빅데이터 분석(Hadoop)의 결합으로 타 안전 관리 분야(야생동물·시설 모니터링 등)로의 기술 전파 가능.



CREATE TABLE "ANGLE_INSIGHT" (
	"고유 id"	INT		NOT NULL,
	"camera_id"	INT		NULL,
	"수집 프레임 수"	INT		NULL,
	"조류 발견 집계"	INT		NULL,
	"앵글 중심점과 x오프셋"	FLOAT		NULL,
	"앵글 중심점과 y오프셋"	FLOAT		NULL
);

CREATE TABLE "SHORT_TERM_RADAR_SENSOR" (
	"레이더 ID"	INT		NOT NULL,
	"공항 ID"	INT		NULL,
	"map_x"	DECIMAL(10, 2)		NULL,
	"map_y"	DECIMAL(10, 2)		NULL,
	"고도"	INT		NULL,
	"created_at"	DATETIME		NULL,
	"updated_at"	DATETIME		NULL
);

CREATE TABLE "LINE_CHART_YEAR" (
	"고유 id"	INT		NOT NULL,
	"년"	INT		NULL,
	"조류 발견 집계"	INT		NULL,
	"센서 타입"	ENUM		NULL
);

CREATE TABLE "LINE_CHART_DAY" (
	"고유 id"	INT		NOT NULL,
	"년"	INT		NULL,
	"월"	INT		NULL,
	"일"	INT		NULL,
	"조류 발견 집계"	INT		NULL,
	"센서 타입"	ENUM		NULL
);

CREATE TABLE "CAMERA" (
	"camera_id"	INT		NOT NULL,
	"airport_id"	INT		NULL,
	"name"	VARCHAR(100)		NULL,
	"stream_url"	VARCHAR(255)		NULL,
	"lat"	DECIMAL(10, 6)		NULL,
	"lon"	DECIMAL(10, 6)		NULL,
	"map_x"	DECIMAL(10, 2)		NULL,
	"map_y"	DECIMAL(10, 2)		NULL,
	"heading_deg"	INT		NULL,
	"fov_deg"	INT		NULL,
	"is_active"	BOOLEAN		NULL,
	"created_at"	DATETIME		NULL
);

CREATE TABLE "LINE_CHART_MONTH" (
	"고유 id"	INT		NOT NULL,
	"년"	INT		NULL,
	"월"	INT		NULL,
	"조류 발견 집계"	INT		NULL,
	"센서 타입"	ENUM		NULL
);

CREATE TABLE "RADAR_HEATMAP_AGG" (
	"히트맵 집계 레코드 고유 ID"	INT		NOT NULL,
	"집계 시작 시각"	DATETIME		NULL,
	"집계 종료 시각"	DATETIME		NULL,
	"고도 필터 기준값(미터)"	INTEGER		NULL,
	"가로 방향 grid index"	INTEGER		NULL,
	"세로 방향 grid index"	INTEGER		NULL,
	"해당 셀 중심의 위도"	DECIMAL		NULL,
	"헤당 셀 중심의 경도"	DECIMAL		NULL,
	"해당 셀의 최소 위도"	DECIMAL		NULL,
	"해당 셀의 최소 경도"	DECIMAL		NULL,
	"해당 셀의 최대 위도"	DECIMAL		NULL,
	"해당 셀의 최대 경도"	DECIMAL		NULL,
	"해당 시간 구간 + 고도 필터 + 셀 구간 내 탐지된 새 개체 수"	INTEGER		NULL,
	"집계 데이터 생성된 시각"	DATETIME		NULL
);

CREATE TABLE "AIRPORT" (
	"airport_id"	INT		NOT NULL,
	"name"	VARCHAR(255)		NULL,
	"iata_code"	VARCHAR(10)		NULL,
	"icao_code"	VARCHAR(10)		NULL,
	"lat"	DECIMAL(10, 6)		NULL,
	"lon"	DECIMAL(10, 6)		NULL
);

CREATE TABLE "LINE_CHART_HOUR" (
	"고유 id"	INT		NOT NULL,
	"년"	INT		NULL,
	"월"	INT		NULL,
	"일"	INT		NULL,
	"시간"	INT		NULL,
	"조류 발견 집계"	INT		NULL,
	"센서 타입"	ENUM		NULL
);

CREATE TABLE "CCTV_FRAME_INGEST" (
	"ingest_id"	INT		NOT NULL,
	"camera_id"	INT		NULL,
	"ingested_at"	DATETIME		NULL,
	"s3_path"	VARCHAR(512)		NULL,
	"frame_width"	INT		NULL,
	"frame_height"	INT		NULL,
	"model_version"	VARCHAR(50)		NULL
);

COMMENT ON COLUMN "CCTV_FRAME_INGEST"."s3_path" IS 'MinIO/HDFS 경로';

CREATE TABLE "CCTV_DETECTION" (
	"detection_id"	INT		NOT NULL,
	"ingest_id"	INT		NULL,
	"object_class"	VARCHAR(50)		NULL,
	"confidence"	DECIMAL(5, 2)		NULL,
	"bbox_x"	INT		NULL,
	"bbox_y"	INT		NULL,
	"bbox_w"	INT		NULL,
	"bbox_h"	INT		NULL
);

COMMENT ON COLUMN "CCTV_DETECTION"."object_class" IS 'bird';

ALTER TABLE "ANGLE_INSIGHT" ADD CONSTRAINT "PK_ANGLE_INSIGHT" PRIMARY KEY (
	"고유 id"
);

ALTER TABLE "SHORT_TERM_RADAR_SENSOR" ADD CONSTRAINT "PK_SHORT_TERM_RADAR_SENSOR" PRIMARY KEY (
	"레이더 ID"
);

ALTER TABLE "LINE_CHART_YEAR" ADD CONSTRAINT "PK_LINE_CHART_YEAR" PRIMARY KEY (
	"고유 id"
);

ALTER TABLE "LINE_CHART_DAY" ADD CONSTRAINT "PK_LINE_CHART_DAY" PRIMARY KEY (
	"고유 id"
);

ALTER TABLE "CAMERA" ADD CONSTRAINT "PK_CAMERA" PRIMARY KEY (
	"camera_id"
);

ALTER TABLE "LINE_CHART_MONTH" ADD CONSTRAINT "PK_LINE_CHART_MONTH" PRIMARY KEY (
	"고유 id"
);

ALTER TABLE "RADAR_HEATMAP_AGG" ADD CONSTRAINT "PK_RADAR_HEATMAP_AGG" PRIMARY KEY (
	"히트맵 집계 레코드 고유 ID"
);

ALTER TABLE "AIRPORT" ADD CONSTRAINT "PK_AIRPORT" PRIMARY KEY (
	"airport_id"
);

ALTER TABLE "LINE_CHART_HOUR" ADD CONSTRAINT "PK_LINE_CHART_HOUR" PRIMARY KEY (
	"고유 id"
);

ALTER TABLE "CCTV_FRAME_INGEST" ADD CONSTRAINT "PK_CCTV_FRAME_INGEST" PRIMARY KEY (
	"ingest_id"
);

ALTER TABLE "CCTV_DETECTION" ADD CONSTRAINT "PK_CCTV_DETECTION" PRIMARY KEY (
	"detection_id"
);





# API

---

| **번호**              | **구분**                                                     | **기능**            | **Method/Type** | **URL / Event message**                     | **반환 데이터 예시**                   | **설명** | 질문 |
| --------------------- | ------------------------------------------------------------ | ------------------- | --------------- | ------------------------------------------- | -------------------------------------- | -------- | ---- |
| **1**                 | HTTP                                                         | 일자/날씨 정보 조회 | **GET**         | `api/short/status`                          | `{  serverTime: "2026-03-06T09:23:00", |          |      |
| temp: 30,             |                                                              |                     |                 |                                             |                                        |          |      |
| wind: 3.2,            |                                                              |                     |                 |                                             |                                        |          |      |
| weather: "맑음"    }` | 서버시간+날씨 api데이터를 1시간 마다 새로 호출하여 데이터 동기화 | • 바람 :            |                 |                                             |                                        |          |      |
| • 날씨 :              |                                                              |                     |                 |                                             |                                        |          |      |
| **2**                 | HTTP                                                         | CCTV 과거 로그 조회 | **GET**         | `api/cctv/short/logs?cctvId={id}&limit={n}` | `[                                     |          |      |
| {                     |                                                              |                     |                 |                                             |                                        |          |      |

    "cameraId": 1,
    "ingestId": 120,
    "ingestedAt": "2026-03-06T15:30:00",
    "s3Path":  "[https://example.com/images/cctv01/log001.jpg](https://example.com/images/cctv01/log001.jpg)",
    "frameWidth": 1280,
    "frameHeight": 720,
    "detections": [
      {
        "detectionId": 1,
        "bboxX": 320,
        "bboxY": 240,
        "bboxW": 100,
        "bboxH": 200
      }, ... 
    ]

  }, ...
]` | **모달 진입 시점 초기화용.
로그(**

 | ingest id가 로그기록이고 detection id가 탐지 객체 식별자인거죠?
하나의 로그에 여러 객체가 탐지될 수 있으니까?
아이디는 왜 다 varchar인가요? 자동 증가가 아니니까? → number로 변경하기로 햇음 |
| **3** | HTTP | CCTV 맵 데이터 | **GET** | `api/cctv/short/map`  | `{
    "airportId": 1,
  "cctvList": [
    {
      "cameraId": 2,
      "mapX": 0.12,
      "mapY": 0.20,
      "headingDeg": 45,
      "fovDeg": 90,
      "ingestCount": 12,
      "totalCount": 45
    }
  ], ...
}` | ingest와 totalcount는 최근 24시간 기준 | heading기준 명확히 할것(0도기준 시계/반시계)
상당히 flat하군요………
erd기준 camera로 되어있음…..아니근데
 |
| 4 | SSE | SSE연결 | SSE | `api/short/sse` |  |  |  |
| 4-1 |  | **실시간 레이더** | event | event: radar-update | `[
  radarId: 1
  {
    birdId: 101, 
    x: 0.20, 
    y: 0.43, 
    z: 3500  //고도는 기본적인 값
  }, ...
]` | **S→C 푸시(1초 간격)**

x, y 는 레이더 중심점기준 & 레이더 반지름 기준. bird ID있는설정 | x,y는 비율인데 고도 단위는?

 |
| 4-2 |  | **조류 탐지 알림+로그** | event | event: cctv-alert | 명세서 2 참고 | **S→C 푸시(이벤트 발생 시)
data는 cctv로그 1개** |  |
| **6** | WebRTC | WebRTC 통신 시작 | WebRTC(C → S) | `ws/cctv` | `{status: "success"}` | 웹RTC 명령(ON/OFF) |  |
| 6-1 |  | CCTV 구독 요청 | WebRTC(C → S) | `{ type: "SUBSCRIBE", cctvId: 1 }`  |  | CCTV-ID 전달 |  |
| 6-2 |  | 스트리밍 데이터 전송 | WebRTC(C → S) | x |  | 바이너리 데이터로 전송 |  |
| 6-3 |  | 구독 취소 | WebRTC(C → S) | `{ type: "UNSUBSCRIBE", cctvId: 1 }` |  | 조회중인 cctv대상 조회 종료 요청
웹소켓 연결 종료가 **아님**
연결 종료시 모든 cctv대상 구독 취소 필요 |  |
| **7-1** | HTTP | 시간별 RADAR 조류 추이 | **GET** | `/api/radar/long/trends?period=DAY` | `{
  "sensortype": "radar",
  "granularity": "day",
  "fixedSize": 30,
  "range": {
    "from": "2025-02-11",
    "to": "2025-03-12"
  },
  "data": [
    {
      "key": "2025-02-11",
      "label": "02-11",
      "value": 4
    },
    {
      "key": "2025-02-12",
      "label": "02-12",
      "value": 0
    },
     ...
    {
      "key": "2025-03-12",
      "label": "03-12",
      "value": 7
    }
  ]
}` | 기간별 조류 통계 데이터.
쿼리파라미터는 **대문자**
(year/month/day/hour)
<라벨>
  • year : “2025” 전체
  • month: “2025-03” 1년
  • day: “2025-03-12” 31일
  • hour:  “2025-03-12T18” → 현시점~24

 | 
해당 periodLabel에 해당하는 event_count(radar) 집계해서 보내줌
테이블 분리해서 관리할건가요? |
| **7-2** | HTTP | 시간별 CCTV 조류 추이 | GET | `/api/cctv/long/trends?period=DAY` | `{
  "sensortype": "cctv",
  "granularity": "day",
  "fixedSize": 30,
  "range": {
    "from": "2025-02-11",
    "to": "2025-03-12"
  },
  "data": [
    {
      "key": "2025-02-11",
      "label": "02-11",
      "value": 4
    },
    {
      "key": "2025-02-12",
      "label": "02-12",
      "value": 0
    },
     ...
    {
      "key": "2025-03-12",
      "label": "03-12",
      "value": 7
    }
  ]
}` |  |  |
| **8** | HTTP | 조류 밀집도 데이터(히트맵) | **GET** | `/api/long/paths?period={type}&height={d}` | `{
  "period": "DAY",
  "height": 1000,
  "birds": [
    {
      x: 2, 
      y: 4, 
      count: 101
    }, ...
  ]
}` | 기간별 위험고도(1km) 이내 조류 데이터를 받아와 위성 지도위에 시각화.
구역별로 출몰횟수 데이터를 가져와서 많이출몰=짙은색 으로 칠하기.
x,y는 그리드 인덱스
데이터 없으면 보내지 마세요
(49,49) | 1단위
기간: 1일, 1개월, 1달, 1년
고도 범위 : 1000 3000 5000

어떤 차트 사용할 지랑, 격자 단위(10000분할) 백엔드에게 알려주기.
BIRDid는 없는걸로 |
| **9** | HTTP | CCTV별 각도 분석 보고서 | **GET** | `/api/cctv/long/angle` | `[
    {
      "cctvId": 3,
      "ingestCount": 12,
      "totalCount": 45,
      "offset_x": 20,
      "offset_y": -50,
    }, ...
  ]`
 | CCTV별로 해당일 기준 1주일 전 조류 포착 통계 가져옴.
집계횟수는 ingest개수, 전체개체수는 detection 총계(빈도 및 평균 계산용)
offset은 detection된 모든 개체의 중심점과 카메라 중심점과의 오차임. 그만큼 카메라 각도 조정 인사이트 제공에 쓰임.  | offset은 픽셀 단위 → cctv화면 전체 크기 데이터 필요 |
|  |  |  |  |  |  |  |  |

ApiResponse<T> 구조

```jsx
{
"success": boolean, // 요청 성공 여부
"message": string,  // 응답 관련 메시지
"data": Object      // 실제 데이터 (데이터가 없을 경우 null)
}
```