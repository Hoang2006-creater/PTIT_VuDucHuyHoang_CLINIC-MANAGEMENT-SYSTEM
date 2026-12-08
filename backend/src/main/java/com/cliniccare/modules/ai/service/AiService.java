package com.cliniccare.modules.ai.service;

import com.cliniccare.modules.ai.dto.request.SymptomAnalysisRequest;
import com.cliniccare.modules.ai.dto.response.AiStatusResponse;
import com.cliniccare.modules.ai.dto.response.SymptomAnalysisResponse;

public interface AiService {

    AiStatusResponse getStatus();

    SymptomAnalysisResponse analyzeSymptoms(SymptomAnalysisRequest request);
}
