package com.example.pigge_server.controller;

import com.example.pigge_server.ai.AiClient;
import com.example.pigge_server.dto.ChatRequest;
import com.example.pigge_server.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiClient aiClient;

    /**
     * 자유 대화형 AI 채팅 엔드포인트.
     * 안드로이드 앱이 사용자 질문(+ 필요한 맥락)을 프롬프트로 보내면,
     * 로컬 Ollama 모델(AiClient)의 답변을 그대로 반환한다.
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String message = request.getMessage();
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String reply = aiClient.ask(message);
        return ResponseEntity.ok(new ChatResponse(reply));
    }
}
