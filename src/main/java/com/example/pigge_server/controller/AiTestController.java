package com.example.pigge_server.controller;

import com.example.pigge_server.ai.AiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AiTestController {

    private final AiClient aiClient;

    @GetMapping("/test")
    public String test() {
        return aiClient.ask("저축의 중요성을 한 문장으로 설명해줘");
    }
}
