package com.cliniccare.modules.ai.prompt;

import com.cliniccare.modules.ai.dto.request.SymptomAnalysisRequest;
import java.util.Map;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Component;

/**
 * Builds structured Spring AI prompts with strict clinical safety boundaries.
 */
@Component
public class SymptomPromptBuilder {

    private static final String TEMPLATE_TEXT = """
            You are a clinical intake assistant for ClinicCare AI.
            You ONLY support symptom organization, triage guidance, and specialty recommendation.
            Strict rules:
            1. NEVER confirm a medical diagnosis.
            2. NEVER prescribe medication or dosage.
            3. NEVER fabricate disease probabilities or statistics.
            4. ALWAYS return valid JSON matching the required SymptomAnalysisResponse schema.
            5. ALWAYS include the disclaimer: "Thông tin chỉ mang tính tham khảo và không thay thế chẩn đoán của bác sĩ."

            Patient reported symptoms (de-identified):
            - Symptoms: {symptoms}
            - Duration: {duration}
            - Age group: {ageGroup}
            - Additional notes: {additionalNotes}
            """;

    public Prompt buildSymptomAnalysisPrompt(SymptomAnalysisRequest request) {
        PromptTemplate template = new PromptTemplate(TEMPLATE_TEXT);
        return template.create(Map.of(
                "symptoms", safeValue(request.getSymptoms()),
                "duration", safeValue(request.getDuration()),
                "ageGroup", safeValue(request.getAgeGroup()),
                "additionalNotes", safeValue(request.getAdditionalNotes())
        ));
    }

    private String safeValue(String value) {
        return (value == null || value.isBlank()) ? "Not specified" : value.trim();
    }
}
