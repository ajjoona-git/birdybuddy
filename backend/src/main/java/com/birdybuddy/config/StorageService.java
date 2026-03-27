package com.birdybuddy.config;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class StorageService {

    private final MinioClient presignedMinioClient;

    @Value("${MINIO_BUCKET}")
    private String bucket;

    public StorageService(@Qualifier("presignedMinioClient") MinioClient presignedMinioClient) {
        this.presignedMinioClient = presignedMinioClient;
    }

    public String resolveUrl(String storedPath) {
        if (storedPath == null || storedPath.isBlank() || !storedPath.startsWith("s3://")) {
            return storedPath;
        }

        try {
            URI uri = URI.create(storedPath);
            String bucketName = uri.getHost();
            String objectPath = uri.getPath();
            if (bucketName == null || bucketName.isBlank() || objectPath == null || objectPath.length() <= 1) {
                return storedPath;
            }
            return getPresignedUrl(bucketName, objectPath.substring(1));
        } catch (Exception e) {
            log.warn("MinIO presigned URL 생성 실패, 원본 경로를 사용합니다: {}", storedPath, e);
            return storedPath;
        }
    }

    public String getPresignedUrl(String objectPath) {
        return getPresignedUrl(bucket, objectPath);
    }

    private String getPresignedUrl(String bucketName, String objectPath) {
        try {
            return presignedMinioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucketName)
                            .object(objectPath)
                            .method(Method.GET)
                            .expiry(1, TimeUnit.HOURS)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate presigned URL: " + objectPath, e);
        }
    }
}
