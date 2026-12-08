package com.cliniccare.modules.ai.controller;

import com.cliniccare.common.constant.AppConstants;
import com.cliniccare.common.response.ApiResponse;
import com.cliniccare.modules.ai.dto.response.AiStatusResponse;
import com.cliniccare.modules.ai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.AI_BASE_PATH)
@RequiredArgsConstructor
@Tag(name = "AI Foundation", description = "AI module status and configuration readiness endpoints")
public class AiStatusController {

    private final AiService aiService;

    @GetMapping("/status")
    @Operation(summary = "Check AI module feature-flag status (authenticated users only)")
    public ResponseEntity<ApiResponse<AiStatusResponse>> getAiStatus() {
        return ResponseEntity.ok(ApiResponse.success("AI module status retrieved", aiService.getStatus()));
    }
}
