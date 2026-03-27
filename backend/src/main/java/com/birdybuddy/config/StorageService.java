package com.birdybuddy.config;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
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
            log.warn("MinIO presigned URL generation failed, returning stored path: {}", storedPath, e);
            return storedPath;
        }
    }

    public String getPresignedUrl(String objectPath) {
        return getPresignedUrl(bucket, objectPath);
    }

    private String getPresignedUrl(String bucketName, String objectPath) {
        try {
            String presignedUrl = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucketName)
                            .object(objectPath)
                            .method(Method.GET)
                            .expiry(1, TimeUnit.HOURS)
                            .build()
            );
            return rewriteToPublicEndpoint(presignedUrl);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate presigned URL: " + objectPath, e);
        }
    }

    private String rewriteToPublicEndpoint(String presignedUrl) {
        if (publicEndpoint == null || publicEndpoint.isBlank()) {
            return presignedUrl;
        }

        try {
            URI signedUri = URI.create(presignedUrl);
            URI publicUri = URI.create(publicEndpoint);
            String rewrittenPath = mergePath(publicUri.getPath(), signedUri.getPath());

            return new URI(
                    publicUri.getScheme(),
                    signedUri.getUserInfo(),
                    publicUri.getHost(),
                    publicUri.getPort(),
                    rewrittenPath,
                    signedUri.getQuery(),
                    signedUri.getFragment()
            ).toString();
        } catch (IllegalArgumentException | URISyntaxException e) {
            log.warn("Failed to rewrite MinIO presigned URL to public endpoint: {}", publicEndpoint, e);
            return presignedUrl;
        }
    }

    private String mergePath(String basePath, String signedPath) {
        String normalizedBase = normalizeBasePath(basePath);
        String normalizedSigned = signedPath == null || signedPath.isBlank() ? "" : signedPath;

        if (normalizedBase.isEmpty()) {
            return normalizedSigned;
        }
        return normalizedBase + normalizedSigned;
    }

    private String normalizeBasePath(String path) {
        if (path == null || path.isBlank() || "/".equals(path)) {
            return "";
        }

        String normalized = path.startsWith("/") ? path : "/" + path;
        return normalized.endsWith("/") ? normalized.substring(0, normalized.length() - 1) : normalized;
    }
}
