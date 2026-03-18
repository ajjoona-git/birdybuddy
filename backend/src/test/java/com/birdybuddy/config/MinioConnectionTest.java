package com.birdybuddy.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MinIO 연결 테스트 — 로컬 MinIO 컨테이너가 실행 중이어야 합니다.
 * 실행 전: docker compose -f docker-compose.local.yml up -d minio
 */
class MinioConnectionTest {

    private final MinioClient client = MinioClient.builder()
            .endpoint("http://localhost:9000")
            .credentials("admin", "adminpassword")
            .build();

    @Test
    void 버킷_생성_및_존재_확인() throws Exception {
        String bucket = "birdybuddy-test";

        if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }

        boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        assertTrue(exists, "버킷이 존재해야 합니다");
    }
}
