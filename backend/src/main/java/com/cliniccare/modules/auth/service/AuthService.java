package com.cliniccare.modules.auth.service;

import com.cliniccare.modules.auth.dto.request.LoginRequest;
import com.cliniccare.modules.auth.dto.request.RegisterRequest;
import com.cliniccare.modules.auth.dto.response.AuthResponse;
import com.cliniccare.modules.auth.dto.response.UserProfileResponse;

public interface AuthService {

    record AuthTokensResult(AuthResponse response, String rawRefreshToken) {
    }

    UserProfileResponse register(RegisterRequest request);

    AuthTokensResult login(LoginRequest request);

    AuthTokensResult refresh(String rawRefreshToken);

    void logout(String rawRefreshToken);

    UserProfileResponse getCurrentUser(Long userId);
}
