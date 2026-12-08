package com.cliniccare.modules.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cliniccare.common.exception.BusinessException;
import com.cliniccare.common.exception.ErrorCode;
import com.cliniccare.common.util.TokenHashUtil;
import com.cliniccare.config.JwtProperties;
import com.cliniccare.modules.auth.dto.request.LoginRequest;
import com.cliniccare.modules.auth.dto.request.RegisterRequest;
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
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenProvider jwtTokenProvider;

    private JwtProperties jwtProperties;
    private AuthMapper authMapper;
    private Clock fixedClock;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setAccessExpirationMs(900_000L);
        jwtProperties.setRefreshExpirationMs(604_800_000L);

        authMapper = new AuthMapper();
        fixedClock = Clock.fixed(Instant.parse("2026-12-08T08:00:00Z"), ZoneOffset.UTC);

        authService = new AuthServiceImpl(
                userRepository,
                roleRepository,
                refreshTokenRepository,
                passwordEncoder,
                jwtTokenProvider,
                jwtProperties,
                authMapper,
                fixedClock
        );
    }

    @Test
    void register_shouldCreatePatientUserSuccessfully() {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Nguyen Van An")
                .email("An.Nguyen@Example.com")
                .password("StrongPass123")
                .phoneNumber("0901234567")
                .build();

        Role patientRole = Role.builder().name(RoleName.ROLE_PATIENT).build();
        patientRole.setId(3L);

        when(userRepository.existsByEmailIgnoreCase("an.nguyen@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.ROLE_PATIENT)).thenReturn(Optional.of(patientRole));
        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(10L);
            saved.setCreatedAt(Instant.now(fixedClock));
            return saved;
        });

        UserProfileResponse response = authService.register(request);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getEmail()).isEqualTo("an.nguyen@example.com");
        assertThat(response.getFullName()).isEqualTo("Nguyen Van An");
        assertThat(response.getRoles()).containsExactly("ROLE_PATIENT");
        assertThat(response.isEnabled()).isTrue();
    }

    @Test
    void register_shouldThrowConflictWhenEmailAlreadyExists() {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Nguyen Van An")
                .email("existing@example.com")
                .password("StrongPass123")
                .build();

        when(userRepository.existsByEmailIgnoreCase("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.EMAIL_ALREADY_EXISTS);
    }

    @Test
    void login_shouldReturnAccessTokenAndPersistHashedRefreshToken() {
        User user = createPatientUser(1L, "patient@example.com", "$2a$10$hashed");
        LoginRequest request = new LoginRequest("patient@example.com", "StrongPass123");

        when(userRepository.findByEmailIgnoreCase("patient@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("StrongPass123", "$2a$10$hashed")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(1L, "patient@example.com", List.of("ROLE_PATIENT")))
                .thenReturn("jwt-access-token");
        when(jwtTokenProvider.getAccessExpirationSeconds()).thenReturn(900L);

        AuthService.AuthTokensResult result = authService.login(request);

        assertThat(result.response().getAccessToken()).isEqualTo("jwt-access-token");
        assertThat(result.response().getTokenType()).isEqualTo("Bearer");
        assertThat(result.rawRefreshToken()).isNotBlank();

        ArgumentCaptor<RefreshToken> tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());
        RefreshToken savedToken = tokenCaptor.getValue();
        assertThat(savedToken.getTokenHash()).isEqualTo(TokenHashUtil.sha256Hex(result.rawRefreshToken()));
        assertThat(savedToken.getTokenHash()).isNotEqualTo(result.rawRefreshToken());
        assertThat(savedToken.isRevoked()).isFalse();
    }

    @Test
    void login_shouldThrowUnauthorizedWhenPasswordIsWrong() {
        User user = createPatientUser(1L, "patient@example.com", "$2a$10$hashed");
        LoginRequest request = new LoginRequest("patient@example.com", "WrongPass123");

        when(userRepository.findByEmailIgnoreCase("patient@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPass123", "$2a$10$hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_CREDENTIALS);
    }

    @Test
    void refresh_shouldRotateRefreshTokenAndRevokeOldToken() {
        User user = createPatientUser(1L, "patient@example.com", "$2a$10$hashed");
        String oldRawToken = "old-refresh-token-raw";
        String oldHash = TokenHashUtil.sha256Hex(oldRawToken);

        RefreshToken existing = RefreshToken.builder()
                .user(user)
                .tokenHash(oldHash)
                .expiresAt(Instant.now(fixedClock).plusSeconds(3600))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByTokenHash(oldHash)).thenReturn(Optional.of(existing));
        when(jwtTokenProvider.generateAccessToken(1L, "patient@example.com", List.of("ROLE_PATIENT")))
                .thenReturn("rotated-access-token");
        when(jwtTokenProvider.getAccessExpirationSeconds()).thenReturn(900L);

        AuthService.AuthTokensResult result = authService.refresh(oldRawToken);

        assertThat(result.response().getAccessToken()).isEqualTo("rotated-access-token");
        assertThat(result.rawRefreshToken()).isNotBlank().isNotEqualTo(oldRawToken);
        assertThat(existing.isRevoked()).isTrue();
        assertThat(existing.getRevokedAt()).isEqualTo(Instant.now(fixedClock));
        assertThat(existing.getReplacedByTokenHash()).isEqualTo(TokenHashUtil.sha256Hex(result.rawRefreshToken()));
    }

    @Test
    void refresh_shouldRejectExpiredRefreshToken() {
        User user = createPatientUser(1L, "patient@example.com", "$2a$10$hashed");
        String expiredRawToken = "expired-refresh-token";
        String expiredHash = TokenHashUtil.sha256Hex(expiredRawToken);

        RefreshToken existing = RefreshToken.builder()
                .user(user)
                .tokenHash(expiredHash)
                .expiresAt(Instant.now(fixedClock).minusSeconds(60))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByTokenHash(expiredHash)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> authService.refresh(expiredRawToken))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.REFRESH_TOKEN_INVALID);

        assertThat(existing.isRevoked()).isTrue();
        verify(refreshTokenRepository).save(existing);
    }

    @Test
    void refresh_shouldRevokeAllUserTokensWhenRevokedTokenIsReused() {
        User user = createPatientUser(42L, "patient@example.com", "$2a$10$hashed");
        String reusedRawToken = "reused-token";
        String reusedHash = TokenHashUtil.sha256Hex(reusedRawToken);

        RefreshToken revokedToken = RefreshToken.builder()
                .user(user)
                .tokenHash(reusedHash)
                .expiresAt(Instant.now(fixedClock).plusSeconds(3600))
                .revoked(true)
                .build();

        when(refreshTokenRepository.findByTokenHash(reusedHash)).thenReturn(Optional.of(revokedToken));

        assertThatThrownBy(() -> authService.refresh(reusedRawToken))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.REFRESH_TOKEN_INVALID);

        verify(refreshTokenRepository).revokeAllActiveTokensByUserId(eq(42L), eq(Instant.now(fixedClock)));
    }

    @Test
    void logout_shouldRevokeActiveRefreshToken() {
        User user = createPatientUser(1L, "patient@example.com", "$2a$10$hashed");
        String rawToken = "active-logout-token";
        String tokenHash = TokenHashUtil.sha256Hex(rawToken);

        RefreshToken activeToken = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(Instant.now(fixedClock).plusSeconds(3600))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByTokenHash(tokenHash)).thenReturn(Optional.of(activeToken));

        authService.logout(rawToken);

        assertThat(activeToken.isRevoked()).isTrue();
        assertThat(activeToken.getRevokedAt()).isEqualTo(Instant.now(fixedClock));
        verify(refreshTokenRepository).save(activeToken);
    }

    private User createPatientUser(Long id, String email, String passwordHash) {
        Role role = Role.builder().name(RoleName.ROLE_PATIENT).build();
        role.setId(3L);
        User user = User.builder()
                .email(email)
                .passwordHash(passwordHash)
                .fullName("Patient Test")
                .enabled(true)
                .roles(Set.of(role))
                .build();
        user.setId(id);
        return user;
    }
}
