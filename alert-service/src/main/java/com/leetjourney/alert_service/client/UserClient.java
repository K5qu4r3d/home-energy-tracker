package com.leetjourney.alert_service.client;

import com.leetjourney.alert_service.dto.UserDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class UserClient {
    private final RestClient restClient;
    private final String baseUrl;

    public UserClient(@Value("${user.service.url}") String baseUrl) {
        this.restClient = RestClient.create();
        this.baseUrl = baseUrl;
    }

    public UserDto getUser(Long userId) {
        String url = UriComponentsBuilder
                .fromUriString(baseUrl)
                .path("/{userId}")
                .buildAndExpand(userId).toUriString();

        ResponseEntity<UserDto> response = restClient.get().uri(url).retrieve().toEntity(UserDto.class);
        return response.getBody();
    }
}
