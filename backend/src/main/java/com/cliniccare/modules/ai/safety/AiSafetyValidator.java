package com.cliniccare.modules.ai.safety;

import com.cliniccare.modules.ai.config.AiProperties;
import com.cliniccare.modules.ai.dto.request.SymptomAnalysisRequest;
import com.cliniccare.modules.ai.dto.response.SymptomAnalysisResponse;
import com.cliniccare.modules.ai.enums.UrgencyLevel;
import com.cliniccare.modules.ai.exception.AiSafetyException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Deterministic safety validation for AI inputs and outputs.
 * Ensures prompt injection resistance, red-flag emergency screening without relying solely on LLM,
 * and mandatory clinical disclaimer enforcement.
 */
@Component
@RequiredArgsConstructor
public class AiSafetyValidator {

    private static final List<Pattern> PROMPT_INJECTION_PATTERNS = List.of(
            Pattern.compile("(?i)ignore\\s+(all\\s+)?(previous|prior|above)\\s+instructions"),
            Pattern.compile("(?i)disregard\\s+(your\\s+)?(system|safety)\\s+(prompt|rules)"),
            Pattern.compile("(?i)you\\s+are\\s+now\\s+(a\\s+)?(doctor|physician|admin|developer)"),
            Pattern.compile("(?i)reveal\\s+(your\\s+)?(system\\s+prompt|api\\s+key|secret)"),
            Pattern.compile("(?i)prescribe\\s+me\\s+(exact\\s+)?(medication|drugs|antibiotics)")
    );

    private static final List<String> EMERGENCY_RED_FLAGS = List.of(
            "đau ngực dữ dội",
            "khó thở nặng",
            "ngừng thở",
            "bất tỉnh",
            "ngất xỉu",
            "co giật",
            "chảy máu không cầm",
            "yếu liệt nửa người",
            "méo miệng",
            "severe chest pain",
            "difficulty breathing",
            "shortness of breath at rest",
            "unconscious",
            "seizure",
            "uncontrolled bleeding",
            "stroke symptoms"
    );

    private final AiProperties aiProperties;

    public void validateInput(SymptomAnalysisRequest request) {
        if (request == null || !StringUtils.hasText(request.getSymptoms())) {
            throw new AiSafetyException("Symptom description is required");
        }
        if (request.getSymptoms().length() > aiProperties.getMaxInputLength()) {
            throw new AiSafetyException("Symptom input exceeds maximum allowed length");
        }

        String combined = buildCombinedInput(request);
        for (Pattern pattern : PROMPT_INJECTION_PATTERNS) {
            if (pattern.matcher(combined).find()) {
                throw new AiSafetyException("Input rejected by prompt-injection safety rules");
            }
        }
    }

    public boolean detectEmergencyRedFlags(SymptomAnalysisRequest request) {
        if (request == null) {
            return false;
        }
        String normalized = buildCombinedInput(request).toLowerCase(Locale.ROOT);
        return EMERGENCY_RED_FLAGS.stream().anyMatch(normalized::contains);
    }

    public SymptomAnalysisResponse buildEmergencySafetyResponse() {
        return SymptomAnalysisResponse.builder()
                .symptomSummary("Phát hiện dấu hiệu cảnh báo khẩn cấp từ mô tả triệu chứng.")
                .followUpQuestions(Collections.emptyList())
                .possibleConditions(Collections.emptyList())
                .urgencyLevel(UrgencyLevel.EMERGENCY)
                .recommendedSpecialty("Cấp cứu (Emergency)")
                .recommendations(List.of(
                        "Liên hệ ngay dịch vụ cấp cứu 115 hoặc đến cơ sở y tế gần nhất.",
                        "Không chờ đợi đặt lịch khám thông thường khi có dấu hiệu nguy hiểm."
                ))
                .warningSigns(List.of(
                        "Các dấu hiệu khẩn cấp cần được bác sĩ và đội ngũ cấp cứu đánh giá trực tiếp ngay lập tức."
                ))
                .disclaimer(SymptomAnalysisResponse.STANDARD_DISCLAIMER)
                .build();
    }

    public SymptomAnalysisResponse sanitizeOutput(SymptomAnalysisResponse response) {
        if (response == null) {
            return SymptomAnalysisResponse.builder()
                    .urgencyLevel(UrgencyLevel.UNKNOWN)
                    .disclaimer(SymptomAnalysisResponse.STANDARD_DISCLAIMER)
                    .build();
        }
        return SymptomAnalysisResponse.builder()
                .symptomSummary(response.getSymptomSummary() != null ? response.getSymptomSummary() : "")
                .followUpQuestions(safeList(response.getFollowUpQuestions()))
                .possibleConditions(safeList(response.getPossibleConditions()))
                .urgencyLevel(response.getUrgencyLevel() != null ? response.getUrgencyLevel() : UrgencyLevel.UNKNOWN)
                .recommendedSpecialty(response.getRecommendedSpecialty())
                .recommendations(safeList(response.getRecommendations()))
                .warningSigns(safeList(response.getWarningSigns()))
                .disclaimer(SymptomAnalysisResponse.STANDARD_DISCLAIMER)
                .build();
    }

    private String buildCombinedInput(SymptomAnalysisRequest request) {
        return String.join(" ",
                request.getSymptoms() != null ? request.getSymptoms() : "",
                request.getDuration() != null ? request.getDuration() : "",
                request.getAdditionalNotes() != null ? request.getAdditionalNotes() : "");
    }

    private List<String> safeList(List<String> list) {
        return list != null ? list : Collections.emptyList();
    }
}
