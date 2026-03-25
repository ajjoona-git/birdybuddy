# chore(mock): mock-radar 환경변수 적용 및 Kafka 토픽명 통일 #S14P21A206-89

## 작업 내용
- `mock_radar.py` 하드코딩된 기본값을 환경변수로 대체 (`KAFKA_BOOTSTRAP_SERVERS`, `KAFKA_RADAR_TOPIC`, `AIRPORT_ID`, `RADAR_CSV_PATH`)
- `mock_radar.py` csv 인자를 선택적(`nargs="?"`)으로 변경하여 컨테이너 환경에서 `RADAR_CSV_PATH` 환경변수로 대체 가능하도록 수정
- Kafka 토픽명 네이밍 하이픈(`-`) → 점(`.`)으로 통일 (`radar.events`, `radar.transformed`, `video.events`)
- `infra/ec2-data/docker-compose.yml` spark-worker `hostname` 추가

## Jira
close #S14P21A206-89

## 스크린샷

## 로컬 환경 테스트
| Given(조건) | When(행동) | Then(결과) |
| :--- | :--- | :--- |
| `.env`에 `RADAR_CSV_PATH` 설정 | `docker compose up mock-radar` | CSV 경로 인자 없이 컨테이너 정상 실행 |
| `.env`에 `KAFKA_RADAR_TOPIC=radar.events` 설정 | mock-radar 실행 | `radar.events` 토픽으로 메시지 발행 확인 |
