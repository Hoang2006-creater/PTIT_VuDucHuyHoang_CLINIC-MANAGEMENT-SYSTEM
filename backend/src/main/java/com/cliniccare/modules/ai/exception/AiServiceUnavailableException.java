package com.cliniccare.modules.ai.exception;

import com.cliniccare.common.exception.BusinessException;
import com.cliniccare.common.exception.ErrorCode;

public class AiServiceUnavailableException extends BusinessException {

    public AiServiceUnavailableException(String message) {
        super(ErrorCode.AI_SERVICE_UNAVAILABLE, message);
    }
}
