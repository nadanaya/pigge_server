package com.example.pigge_server.service;

import com.example.pigge_server.dto.*;
import com.example.pigge_server.ai.AiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AiClient aiClient;

    @PostMapping("/expense")
    public ExpenseAnalysisResponse analyze(
            @RequestBody ExpenseAnalysisRequest request
    ) {
        String prompt = """
        너는 개인 금융 코치다.
        아래 소비 내역을 분석하고 개선 조언을 제공해라.

        소비 내역:
        %s
        """.formatted(request.getExpenseText());

        String result = aiClient.ask(prompt);
        return new ExpenseAnalysisResponse(result);
    }
}
