package com.birdybuddy.domain.weather.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class KmaWeatherClientConfig {

    @Bean
    public RestClient kmaApiHubRestClient(RestClient.Builder builder, KmaWeatherSettings settings) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(settings.connectTimeoutMillis()))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(settings.readTimeoutMillis()));

        return builder
                .requestFactory(requestFactory)
                .baseUrl(settings.apiHubBaseUrl())
                .build();
    }
}
