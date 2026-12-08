package com.cliniccare.modules.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * De-identified symptom input DTO. Personal identifiers (name, email, phone, national ID)
 * must never be included in AI provider requests.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SymptomAnalysisRequest {

    @NotBlank(message = "Symptom description is required")
    @Size(min = 5, max = 2000, message = "Symptom description must be between 5 and 2000 characters")
    private String symptoms;

    @Size(max = 100, message = "Duration description must not exceed 100 characters")
    private String duration;

    @Size(max = 50, message = "Age group must not exceed 50 characters")
    private String ageGroup;

    @Size(max = 500, message = "Additional notes must not exceed 500 characters")
    private String additionalNotes;
}
