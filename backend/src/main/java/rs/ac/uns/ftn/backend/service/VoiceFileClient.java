package rs.ac.uns.ftn.backend.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class VoiceFileClient {

    private static final Logger log = LoggerFactory.getLogger(VoiceFileClient.class);

    private final RestTemplate restTemplate;

    @Value("${voice-service.base-url}")
    private String voiceServiceBaseUrl;

    public void deleteVoiceFile(String voiceMessageId, String rawToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", rawToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            restTemplate.exchange(
                    voiceServiceBaseUrl + "/api/voice/" + voiceMessageId,
                    HttpMethod.DELETE,
                    entity,
                    Void.class
            );
        } catch (RestClientException e) {
            log.error("Brisanje voice fajla {} nije uspelo: {}", voiceMessageId, e.getMessage());
        }
    }
}