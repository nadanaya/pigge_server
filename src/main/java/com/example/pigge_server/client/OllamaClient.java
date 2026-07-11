package com.example.pigge_server.client;
import com.example.pigge_server.ai.AiClient;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OllamaClient implements AiClient {

    private final RestTemplate restTemplate;

    private static final String URL =
            "http://localhost:11434/api/generate";

    @Override
    public String ask(String prompt) {

        Map<String, Object> body = Map.of(
                "model", "llama3",
                "prompt", prompt,
                "stream", false
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(
                        URL,
                        request,
                        Map.class
                );

        return response.getBody().get("response").toString();
    }
}
