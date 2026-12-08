package com.cliniccare.modules.ai.provider;

import com.cliniccare.modules.ai.dto.response.SymptomAnalysisResponse;
import com.cliniccare.modules.ai.exception.AiServiceUnavailableException;
import org.springframework.ai.chat.prompt.Prompt;

/**
 * Default AI provider active when AI_ENABLED=false.
 * Allows the Spring Boot backend to start and operate without any LLM API key.
 */
public class DisabledAiProvider implements AiProvider {

    @Override
    public String getProviderName() {
        return "disabled";
    }

    @Override
    public boolean isAvailable() {
        return false;
    }

    @Override
    public SymptomAnalysisResponse analyzeSymptoms(Prompt prompt) {
        throw new AiServiceUnavailableException(
                "AI assistant is disabled (AI_ENABLED=false). No external LLM provider is configured.");
    }
}
