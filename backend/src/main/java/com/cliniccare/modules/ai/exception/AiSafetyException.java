package com.cliniccare.modules.ai.exception;

import com.cliniccare.common.exception.BusinessException;
import com.cliniccare.common.exception.ErrorCode;

public class AiSafetyException extends BusinessException {

    public AiSafetyException(String message) {
        super(ErrorCode.AI_SAFETY_VIOLATION, message);
    }
}
