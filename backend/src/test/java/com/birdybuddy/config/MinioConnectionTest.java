package com.birdybuddy.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MinioConnectionTest {

    private final MinioClient client = MinioClient.builder()
            .endpoint(resolveProperty("MINIO_ENDPOINT", "http://localhost:9000"))
            .credentials(
                    resolveProperty("MINIO_ACCESS_KEY", "admin"),
                    resolveProperty("MINIO_SECRET_KEY", "adminpassword")
            )
            .build();

    @Test
    void bucketCanBeCreatedAndChecked() throws Exception {
        String bucket = "birdybuddy-test";

        if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }

        boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        assertTrue(exists, "MinIO bucket should exist after creation.");
    }

    private String resolveProperty(String key, String fallback) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }

        String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        return fallback;
    }
}
