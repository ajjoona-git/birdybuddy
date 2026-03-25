#!/bin/bash
# =============================================================================
# [로컬 실행 및 검증용]
# CI/CD 파이프라인에서는 .gitlab-ci.yml의 augment-radar-data Job에서 직접 실행하므로
# 이 스크립트는 필수 파일이 아닙니다.
# =============================================================================
#
# 레이더 데이터 3년치 증강 및 HDFS 적재 스크립트
# 기본값: 2023-03-26 ~ 2026-03-26 (3년)
#
# 사용법:
#   로컬 테스트:  ./run_radar_augment.sh local
#   HDFS 적재:   ./run_radar_augment.sh hdfs
#   둘 다:       ./run_radar_augment.sh both

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
CSV_PATH="${CSV_PATH:-/app/mock-radar/radar.csv}"
END_DATE="${END_DATE:-2026-03-26}"
YEARS="${YEARS:-3}"
LOCAL_OUTPUT="${LOCAL_OUTPUT:-/tmp/augmented_radar}"

cd /app  # data-pipeline 컨테이너 내 작업 디렉토리

case "${1:-hdfs}" in
    local)
        echo "=== 로컬 테스트 모드 ==="
        python -m jobs.radar_augment \
            --csv "$CSV_PATH" \
            --end-date "$END_DATE" \
            --years "$YEARS" \
            --local \
            --output "$LOCAL_OUTPUT"
        ;;
    hdfs)
        echo "=== HDFS 적재 모드 ==="
        python -m jobs.radar_augment \
            --csv "$CSV_PATH" \
            --end-date "$END_DATE" \
            --years "$YEARS" \
            --hdfs
        ;;
    both)
        echo "=== 로컬 + HDFS 모드 ==="
        python -m jobs.radar_augment \
            --csv "$CSV_PATH" \
            --end-date "$END_DATE" \
            --years "$YEARS" \
            --hdfs \
            --local \
            --output "$LOCAL_OUTPUT"
        ;;
    *)
        echo "사용법: $0 [local|hdfs|both]"
        echo ""
        echo "환경변수:"
        echo "  CSV_PATH     - 원본 CSV 경로 (기본: /app/mock-radar/radar.csv)"
        echo "  END_DATE     - 종료 날짜 (기본: 2026-03-26)"
        echo "  YEARS        - 생성 연수 (기본: 3)"
        echo "  LOCAL_OUTPUT - 로컬 저장 경로 (기본: /tmp/augmented_radar)"
        exit 1
        ;;
esac

echo "완료!"
