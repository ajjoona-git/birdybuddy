package com.birdybuddy.domain.cctv.service;

import com.birdybuddy.domain.airport.entity.Camera;
import com.birdybuddy.domain.airport.repository.CameraRepository;
import com.birdybuddy.domain.cctv.dto.CctvWebRtcResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.URISyntaxException;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CctvWebRtcService {

    private final CameraRepository cameraRepository;

    @Value("${app.media-proxy.public-whep-base-url}")
    private String mediaProxyPublicWhepBaseUrl;

    public CctvWebRtcResponse getStream(Integer cctvId) {
        Camera camera = cameraRepository.findById(cctvId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "CCTV camera not found: " + cctvId));

        String streamPath = extractStreamPath(camera.getStreamUrl(), camera.getCameraId());

        return new CctvWebRtcResponse(
                camera.getCameraId(),
                camera.getName(),
                streamPath,
                camera.getStreamUrl(),
                buildWhepUrl(streamPath)
        );
    }

    private String extractStreamPath(String sourceStreamUrl, Integer fallbackCameraId) {
        if (sourceStreamUrl == null || sourceStreamUrl.isBlank()) {
            return String.valueOf(fallbackCameraId);
        }

        try {
            URI uri = new URI(sourceStreamUrl);
            String path = uri.getPath();
            if (path != null && !path.isBlank() && !"/".equals(path)) {
                return trimSlashes(path);
            }
        } catch (URISyntaxException ignored) {
            // Keep treating non-URI values as already-normalized MediaMTX paths.
        }

        return trimSlashes(sourceStreamUrl);
    }

    private String buildWhepUrl(String streamPath) {
        if (mediaProxyPublicWhepBaseUrl == null || mediaProxyPublicWhepBaseUrl.isBlank()) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "Media proxy public WHEP base URL is not configured");
        }

        String normalizedBaseUrl = mediaProxyPublicWhepBaseUrl.endsWith("/")
                ? mediaProxyPublicWhepBaseUrl.substring(0, mediaProxyPublicWhepBaseUrl.length() - 1)
                : mediaProxyPublicWhepBaseUrl;

        return normalizedBaseUrl + "/" + trimSlashes(streamPath) + "/whep";
    }

    private String trimSlashes(String value) {
        return value.replaceAll("^/+", "").replaceAll("/+$", "");
    }
}
