package com.leetjourney.insight_service.client;

import com.leetjourney.insight_service.dto.UsageDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class UsageClient {
    private final RestClient restClient;
    private final String baseUrl;

    public UsageClient(@Value("${usage.service.url}") String baseUrl) {
        this.restClient = RestClient.create();
        this.baseUrl = baseUrl;
    }

    public UsageDto getXDaysUsageForUser(Long userId, int days) {
        String url = UriComponentsBuilder
                .fromUriString(baseUrl)
                .path("/{userId}")
                .queryParam("days", days)
                .buildAndExpand(userId).toUriString();

        ResponseEntity<UsageDto> response = restClient
                .get()
                .uri(url)
                .retrieve()
                .toEntity(UsageDto.class);
        return response.getBody();
    }
}
