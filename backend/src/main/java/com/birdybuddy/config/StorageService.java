package com.birdybuddy.config;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {

    private final MinioClient minioClient;

    @Value("${MINIO_BUCKET}")
    private String bucket;

    @Value("${MINIO_PUBLIC_ENDPOINT:}")
    private String publicEndpoint;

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
            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucketName)
                            .object(objectPath)
                            .method(Method.GET)
                            .expiry(1, TimeUnit.HOURS)
                            .build()
            );
            if (publicEndpoint != null && !publicEndpoint.isBlank()) {
                URI internal = URI.create(url);
                String internalBase = internal.getScheme() + "://" + internal.getHost()
                        + (internal.getPort() != -1 ? ":" + internal.getPort() : "");
                url = url.replace(internalBase, publicEndpoint);
            }
            return url;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate presigned URL: " + objectPath, e);
        }
    }
}
