package com.cliniccare.modules.ai.service;

import com.cliniccare.modules.ai.config.AiProperties;
import com.cliniccare.modules.ai.dto.request.SymptomAnalysisRequest;
import com.cliniccare.modules.ai.dto.response.AiStatusResponse;
import com.cliniccare.modules.ai.dto.response.SymptomAnalysisResponse;
import com.cliniccare.modules.ai.exception.AiServiceUnavailableException;
import com.cliniccare.modules.ai.prompt.SymptomPromptBuilder;
import com.cliniccare.modules.ai.provider.AiProvider;
import com.cliniccare.modules.ai.safety.AiSafetyValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final AiProperties aiProperties;
    private final AiProvider aiProvider;
    private final AiSafetyValidator safetyValidator;
    private final SymptomPromptBuilder promptBuilder;

    @Override
    public AiStatusResponse getStatus() {
        boolean active = aiProperties.isEnabled() && aiProvider.isAvailable();
        return AiStatusResponse.builder()
                .enabled(active)
                .provider(aiProvider.getProviderName())
                .statusMessage(active
                        ? "AI module foundation is active."
                        : "AI module is disabled in Base Project (AI_ENABLED=false).")
                .build();
    }

    @Override
    public SymptomAnalysisResponse analyzeSymptoms(SymptomAnalysisRequest request) {
        if (!aiProperties.isEnabled() || !aiProvider.isAvailable()) {
            throw new AiServiceUnavailableException(
                    "AI assistant is currently disabled. Please consult a clinic doctor directly.");
        }

        // Never log raw patient symptom payloads to application logs.
        safetyValidator.validateInput(request);

        if (safetyValidator.detectEmergencyRedFlags(request)) {
            log.info("Deterministic emergency red-flag safety rule triggered.");
            return safetyValidator.buildEmergencySafetyResponse();
        }

        Prompt prompt = promptBuilder.buildSymptomAnalysisPrompt(request);
        SymptomAnalysisResponse rawResponse = aiProvider.analyzeSymptoms(prompt);
        return safetyValidator.sanitizeOutput(rawResponse);
    }
}
