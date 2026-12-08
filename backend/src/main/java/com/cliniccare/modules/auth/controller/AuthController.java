package com.cliniccare.modules.auth.controller;

import com.cliniccare.common.constant.AppConstants;
import com.cliniccare.common.response.ApiResponse;
import com.cliniccare.common.util.CookieUtil;
import com.cliniccare.config.JwtProperties;
import com.cliniccare.modules.auth.dto.request.LoginRequest;
import com.cliniccare.modules.auth.dto.request.RegisterRequest;
import com.cliniccare.modules.auth.dto.response.AuthResponse;
import com.cliniccare.modules.auth.dto.response.UserProfileResponse;
import com.cliniccare.modules.auth.service.AuthService;
import com.cliniccare.security.service.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.AUTH_BASE_PATH)
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Patient registration, JWT authentication, refresh rotation, and session management")
public class AuthController {

    private final AuthService authService;
    private final CookieUtil cookieUtil;
    private final JwtProperties jwtProperties;

    @PostMapping("/register")
    @Operation(summary = "Register a new patient account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserProfileResponse profile = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Patient account registered successfully", profile));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and issue JWT access token + HttpOnly refresh cookie")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthService.AuthTokensResult result = authService.login(request);
        ResponseCookie refreshCookie = cookieUtil.buildRefreshTokenCookie(
                result.rawRefreshToken(),
                jwtProperties.getRefreshExpirationMs()
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(ApiResponse.success("Login successful", result.response()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token cookie and issue a new JWT access token")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(HttpServletRequest request) {
        String rawRefreshToken = cookieUtil.extractRefreshToken(request).orElse(null);
        AuthService.AuthTokensResult result = authService.refresh(rawRefreshToken);
        ResponseCookie rotatedCookie = cookieUtil.buildRefreshTokenCookie(
                result.rawRefreshToken(),
                jwtProperties.getRefreshExpirationMs()
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, rotatedCookie.toString())
                .body(ApiResponse.success("Token refreshed successfully", result.response()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke current refresh token and clear refresh cookie")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        cookieUtil.extractRefreshToken(request).ifPresent(authService::logout);
        ResponseCookie clearedCookie = cookieUtil.clearRefreshTokenCookie();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearedCookie.toString())
                .body(ApiResponse.successMessage("Logged out successfully"));
    }

    @GetMapping("/me")
    @Operation(summary = "Get currently authenticated user profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUser(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        UserProfileResponse profile = authService.getCurrentUser(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("User profile retrieved", profile));
    }
}
