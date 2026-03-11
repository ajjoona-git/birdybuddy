#!/bin/bash
# ============================================
# HDFS 초기 디렉토리 생성 스크립트
# NameNode가 완전히 기동된 후 실행
# 사용법: bash init-hdfs.sh
# ============================================

set -e

echo "=== HDFS 초기 디렉토리 생성 ==="

# NameNode 준비 대기
echo "NameNode 준비 대기 중..."
until docker exec namenode hdfs dfs -ls / > /dev/null 2>&1; do
    echo "  대기 중..."
    sleep 3
done
echo "NameNode 준비 완료!"

# 디렉토리 생성
echo "레이더 데이터 디렉토리 생성: /data/radar"
docker exec namenode hdfs dfs -mkdir -p /data/radar

echo "영상 데이터 디렉토리 생성: /data/video"
docker exec namenode hdfs dfs -mkdir -p /data/video

# 권한 설정
docker exec namenode hdfs dfs -chmod -R 777 /data

# 확인
echo ""
echo "=== HDFS 디렉토리 목록 ==="
docker exec namenode hdfs dfs -ls -R /data

echo ""
echo "=== 초기화 완료 ==="
