package com.sitapp.voiceservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class AccessControlService {

    private final RestTemplate restTemplate;

    @Value("${main-app.base-url}")
    private String mainAppBaseUrl;

    public boolean isGroupMember(Long groupId, String rawToken) {
        String url = mainAppBaseUrl + "/api/internal/groups/" + groupId + "/access";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + rawToken);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            Boolean result = restTemplate
                    .exchange(url, HttpMethod.GET, request, Boolean.class)
                    .getBody();
            return Boolean.TRUE.equals(result);
        } catch (RestClientException e) {
            return false;
        }
    }
}