package com.cliniccare.modules.ai.dto.response;

import com.cliniccare.modules.ai.enums.UrgencyLevel;
import java.util.Collections;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SymptomAnalysisResponse {

    public static final String STANDARD_DISCLAIMER =
            "Thông tin chỉ mang tính tham khảo và không thay thế chẩn đoán của bác sĩ.";

    @Builder.Default
    private String symptomSummary = "";

    @Builder.Default
    private List<String> followUpQuestions = Collections.emptyList();

    @Builder.Default
    private List<String> possibleConditions = Collections.emptyList();

    @Builder.Default
    private UrgencyLevel urgencyLevel = UrgencyLevel.UNKNOWN;

    private String recommendedSpecialty;

    @Builder.Default
    private List<String> recommendations = Collections.emptyList();

    @Builder.Default
    private List<String> warningSigns = Collections.emptyList();

    @Builder.Default
    private String disclaimer = STANDARD_DISCLAIMER;
}
