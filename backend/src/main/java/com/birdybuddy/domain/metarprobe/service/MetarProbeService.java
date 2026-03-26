package com.birdybuddy.domain.metarprobe.service;

import com.birdybuddy.domain.metarprobe.dto.MetarProbeResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class MetarProbeService {

    private final RestClient.Builder restClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${KMA_API_HUB_BASE_URL:https://apihub.kma.go.kr}")
    private String apiHubBaseUrl;

    @Value("${KMA_API_HUB_AUTH_KEY:}")
    private String authKey;

    public MetarProbeResponse fetch(String icao, String dataType, Integer pageNo, Integer numOfRows) {
        String requestedUrl = UriComponentsBuilder.fromHttpUrl(apiHubBaseUrl)
                .path("/api/typ02/openApi/AmmIwxxmService/getMetar")
                .queryParam("pageNo", pageNo)
                .queryParam("numOfRows", numOfRows)
                .queryParam("dataType", dataType)
                .queryParam("icao", icao)
                .queryParam("authKey", authKey)
                .build(true)
                .toUriString();

        String rawResponse = restClientBuilder.build()
                .get()
                .uri(requestedUrl)
                .retrieve()
                .body(String.class);

        String resultCode = null;
        String resultMsg = null;

        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            resultCode = root.path("response").path("header").path("resultCode").asText(null);
            resultMsg = root.path("response").path("header").path("resultMsg").asText(null);
        } catch (Exception ignored) {
            // Keep raw response only when the payload is not JSON.
        }

        return new MetarProbeResponse(
                requestedUrl,
                icao,
                dataType,
                pageNo,
                numOfRows,
                resultCode,
                resultMsg,
                rawResponse
        );
    }
}
