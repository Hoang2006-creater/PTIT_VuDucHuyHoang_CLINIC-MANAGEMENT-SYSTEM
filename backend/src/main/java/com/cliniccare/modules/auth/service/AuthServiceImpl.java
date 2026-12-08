package com.cliniccare.modules.auth.service;

import com.cliniccare.common.exception.BusinessException;
import com.cliniccare.common.exception.ErrorCode;
import com.cliniccare.common.exception.ResourceNotFoundException;
import com.cliniccare.common.util.TokenHashUtil;
import com.cliniccare.config.JwtProperties;
import com.cliniccare.modules.auth.dto.request.LoginRequest;
import com.cliniccare.modules.auth.dto.request.RegisterRequest;
import com.cliniccare.modules.auth.dto.response.AuthResponse;
import com.cliniccare.modules.auth.dto.response.UserProfileResponse;
import com.cliniccare.modules.auth.entity.RefreshToken;
import com.cliniccare.modules.auth.entity.Role;
import com.cliniccare.modules.auth.entity.User;
import com.cliniccare.modules.auth.enums.RoleName;
import com.cliniccare.modules.auth.mapper.AuthMapper;
import com.cliniccare.modules.auth.repository.RefreshTokenRepository;
import com.cliniccare.modules.auth.repository.RoleRepository;
import com.cliniccare.modules.auth.repository.UserRepository;
import com.cliniccare.security.jwt.JwtTokenProvider;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final AuthMapper authMapper;
    private final Clock clock;

    @Override
    @Transactional
    public UserProfileResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        Role patientRole = roleRepository.findByName(RoleName.ROLE_PATIENT)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.INTERNAL_SERVER_ERROR,
                        "Default patient role is not configured"
                ));

        Set<Role> roles = new HashSet<>();
        roles.add(patientRole);

        User newUser = User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .phoneNumber(StringUtils.hasText(request.getPhoneNumber())
                        ? request.getPhoneNumber().trim()
                        : null)
                .enabled(true)
                .roles(roles)
                .build();

        User savedUser = userRepository.save(newUser);
        return authMapper.toUserProfileResponse(savedUser);
    }

    @Override
    @Transactional
    public AuthTokensResult login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        if (!user.isEnabled()) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        return issueTokensForUser(user);
    }

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public AuthTokensResult refresh(String rawRefreshToken) {
        if (!StringUtils.hasText(rawRefreshToken)) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        String tokenHash = TokenHashUtil.sha256Hex(rawRefreshToken);
        RefreshToken existingToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID));

        Instant now = Instant.now(clock);
        User user = existingToken.getUser();

        if (existingToken.isRevoked()) {
            // Reuse of a revoked refresh token indicates possible token theft; revoke all active sessions.
            log.warn("Detected reuse of revoked refresh token for userId={}. Revoking all active tokens.", user.getId());
            refreshTokenRepository.revokeAllActiveTokensByUserId(user.getId(), now);
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        if (existingToken.isExpired(now)) {
            existingToken.setRevoked(true);
            existingToken.setRevokedAt(now);
            refreshTokenRepository.save(existingToken);
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID);
        }

        if (!user.isEnabled()) {
            existingToken.setRevoked(true);
            existingToken.setRevokedAt(now);
            refreshTokenRepository.save(existingToken);
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        String newRawRefreshToken = TokenHashUtil.generateOpaqueToken();
        String newTokenHash = TokenHashUtil.sha256Hex(newRawRefreshToken);

        existingToken.setRevoked(true);
        existingToken.setRevokedAt(now);
        existingToken.setReplacedByTokenHash(newTokenHash);
        refreshTokenRepository.save(existingToken);

        RefreshToken rotatedToken = RefreshToken.builder()
                .user(user)
                .tokenHash(newTokenHash)
                .expiresAt(now.plusMillis(jwtProperties.getRefreshExpirationMs()))
                .revoked(false)
                .build();
        refreshTokenRepository.save(rotatedToken);

        AuthResponse authResponse = buildAuthResponse(user);
        return new AuthTokensResult(authResponse, newRawRefreshToken);
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        if (!StringUtils.hasText(rawRefreshToken)) {
            return;
        }
        String tokenHash = TokenHashUtil.sha256Hex(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            if (!token.isRevoked()) {
                token.setRevoked(true);
                token.setRevokedAt(Instant.now(clock));
                refreshTokenRepository.save(token);
            }
        });
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return authMapper.toUserProfileResponse(user);
    }

    private AuthTokensResult issueTokensForUser(User user) {
        Instant now = Instant.now(clock);
        String rawRefreshToken = TokenHashUtil.generateOpaqueToken();
        String tokenHash = TokenHashUtil.sha256Hex(rawRefreshToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(now.plusMillis(jwtProperties.getRefreshExpirationMs()))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        AuthResponse authResponse = buildAuthResponse(user);
        return new AuthTokensResult(authResponse, rawRefreshToken);
    }

    private AuthResponse buildAuthResponse(User user) {
        UserProfileResponse profile = authMapper.toUserProfileResponse(user);
        List<String> roles = profile.getRoles();
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roles);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessExpirationSeconds())
                .user(profile)
                .build();
    }
}
