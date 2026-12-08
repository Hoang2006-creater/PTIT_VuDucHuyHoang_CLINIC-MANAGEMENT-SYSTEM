package com.cliniccare.modules.ai.provider;

import com.cliniccare.modules.ai.dto.response.SymptomAnalysisResponse;
import com.cliniccare.modules.ai.enums.UrgencyLevel;
import java.util.Collections;
import java.util.List;
import org.springframework.ai.chat.prompt.Prompt;

/**
 * Technical testing stub active ONLY when AI_ENABLED=true and AI_PROVIDER=mock.
 * Intentionally never fabricates clinical diagnoses or disease probabilities.
 */
public class MockAiProvider implements AiProvider {

    @Override
    public String getProviderName() {
        return "mock";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public SymptomAnalysisResponse analyzeSymptoms(Prompt prompt) {
        return SymptomAnalysisResponse.builder()
                .symptomSummary("Technical test stub active. No clinical AI inference was performed.")
                .followUpQuestions(Collections.emptyList())
                .possibleConditions(Collections.emptyList())
                .urgencyLevel(UrgencyLevel.UNKNOWN)
                .recommendedSpecialty(null)
                .recommendations(List.of("Vui lòng đặt lịch thăm khám trực tiếp với bác sĩ chuyên khoa."))
                .warningSigns(Collections.emptyList())
                .disclaimer(SymptomAnalysisResponse.STANDARD_DISCLAIMER)
                .build();
    }
}
