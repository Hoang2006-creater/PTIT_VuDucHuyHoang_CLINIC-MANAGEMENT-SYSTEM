package com.cliniccare.security.filter;

import com.cliniccare.common.constant.AppConstants;
import com.cliniccare.common.exception.ErrorCode;
import com.cliniccare.common.response.ErrorResponse;
import com.cliniccare.config.CorsProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Defense-in-depth CSRF protection for HttpOnly cookie-authenticated endpoints (/refresh and /logout).
 * When a browser sends a cross-origin POST request, it includes the Origin header; any untrusted origin is rejected.
 */
@Component
@RequiredArgsConstructor
public class CookieOriginValidationFilter extends OncePerRequestFilter {

    private static final Set<String> COOKIE_PROTECTED_PATHS = Set.of(
            AppConstants.AUTH_BASE_PATH + "/refresh",
            AppConstants.AUTH_BASE_PATH + "/logout"
    );

    private final CorsProperties corsProperties;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (HttpMethod.POST.matches(request.getMethod())
                && COOKIE_PROTECTED_PATHS.contains(request.getRequestURI())) {
            String origin = request.getHeader("Origin");
            if (StringUtils.hasText(origin) && !corsProperties.getAllowedOrigins().contains(origin)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                ErrorResponse body = ErrorResponse.of(
                        ErrorCode.FORBIDDEN.getCode(),
                        "Origin is not permitted for cookie-authenticated auth operations"
                );
                objectMapper.writeValue(response.getOutputStream(), body);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
