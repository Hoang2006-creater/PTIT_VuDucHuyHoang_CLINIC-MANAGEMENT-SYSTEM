package com.cliniccare.modules.ai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiStatusResponse {

    private boolean enabled;
    private String provider;
    private String statusMessage;
}
