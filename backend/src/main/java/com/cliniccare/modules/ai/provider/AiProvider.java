package com.cliniccare.modules.ai.provider;

import com.cliniccare.modules.ai.dto.response.SymptomAnalysisResponse;
import org.springframework.ai.chat.prompt.Prompt;

/**
 * Abstraction for LLM providers (e.g., OpenAI, Google Gemini, or Mock for technical testing).
 * Isolates business services from concrete vendor implementations.
 */
public interface AiProvider {

    String getProviderName();

    boolean isAvailable();

    SymptomAnalysisResponse analyzeSymptoms(Prompt prompt);
}
