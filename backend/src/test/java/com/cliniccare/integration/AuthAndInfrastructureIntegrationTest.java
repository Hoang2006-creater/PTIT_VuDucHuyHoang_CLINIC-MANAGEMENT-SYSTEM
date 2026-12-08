package com.cliniccare.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cliniccare.common.constant.AppConstants;
import com.cliniccare.modules.auth.entity.Role;
import com.cliniccare.modules.auth.entity.User;
import com.cliniccare.modules.auth.enums.RoleName;
import com.cliniccare.modules.auth.repository.RoleRepository;
import com.cliniccare.modules.auth.repository.UserRepository;
import com.cliniccare.security.jwt.JwtTokenProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Tag("integration")
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(AuthAndInfrastructureIntegrationTest.RbacTestControllerConfig.class)
class AuthAndInfrastructureIntegrationTest {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("cliniccare_db")
            .withUsername("cliniccare")
            .withPassword("testpass123");

    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7.4-alpine")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void registerContainerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> MYSQL.getJdbcUrl() + "?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC");
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void flywaySeededFourRolesAndRedisAndHealthAreUp() throws Exception {
        assertThat(roleRepository.findByName(RoleName.ROLE_ADMIN)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_DOCTOR)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_PATIENT)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_RECEPTIONIST)).isPresent();

        redisTemplate.opsForValue().set("cliniccare:test:ping", "ok");
        assertThat(redisTemplate.opsForValue().get("cliniccare:test:ping")).isEqualTo("ok");

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void fullAuthFlowRegisterLoginMeRefreshRotationLogoutAndAiDisabled() throws Exception {
        // Attempt public registration with injected role=ROLE_ADMIN: backend must enforce ROLE_PATIENT only.
        String registerJson = """
                {
                  "fullName": "Tran Minh Khoa",
                  "email": "khoa.tran@cliniccare.test",
                  "password": "Password123",
                  "phoneNumber": "0912345678",
                  "role": "ROLE_ADMIN"
                }
                """;

        mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("khoa.tran@cliniccare.test"))
                .andExpect(jsonPath("$.data.roles[0]").value("ROLE_PATIENT"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());

        // Duplicate registration must return 409 Conflict
        mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));

        // Login
        String loginJson = """
                {
                  "email": "khoa.tran@cliniccare.test",
                  "password": "Password123"
                }
                """;
        MvcResult loginResult = mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        JsonNode loginNode = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String accessToken = loginNode.path("data").path("accessToken").asText();
        String setCookieHeader = loginResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertThat(setCookieHeader).contains("HttpOnly").contains("cliniccare_refresh_token=");
        String rawRefresh1 = extractCookieValue(setCookieHeader, "cliniccare_refresh_token");

        // GET /me with Bearer token
        mockMvc.perform(get(AppConstants.AUTH_BASE_PATH + "/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("khoa.tran@cliniccare.test"));

        // GET /ai/status confirms backend runs cleanly with AI_ENABLED=false
        mockMvc.perform(get(AppConstants.AI_BASE_PATH + "/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false))
                .andExpect(jsonPath("$.data.provider").value("disabled"));

        // Refresh rotation
        MvcResult refreshResult = mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/refresh")
                        .cookie(new Cookie("cliniccare_refresh_token", rawRefresh1)))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        String rawRefresh2 = extractCookieValue(
                refreshResult.getResponse().getHeader(HttpHeaders.SET_COOKIE),
                "cliniccare_refresh_token"
        );
        assertThat(rawRefresh2).isNotEqualTo(rawRefresh1);

        // Disallowed Origin on refresh must return 403
        mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/refresh")
                        .header("Origin", "https://evil.example.com")
                        .cookie(new Cookie("cliniccare_refresh_token", rawRefresh2)))
                .andExpect(status().isForbidden());

        // Logout revokes token
        mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/logout")
                        .cookie(new Cookie("cliniccare_refresh_token", rawRefresh2)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("Max-Age=0")));

        // Revoked token cannot refresh
        mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/refresh")
                        .cookie(new Cookie("cliniccare_refresh_token", rawRefresh2)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("REFRESH_TOKEN_INVALID"));
    }

    @Test
    void rbacEnforcesFourRolesAndRejectsUnauthenticatedAccess() throws Exception {
        // Unauthenticated -> 401
        mockMvc.perform(get(AppConstants.AUTH_BASE_PATH + "/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        String adminToken = createUserAndIssueToken("admin@cliniccare.test", RoleName.ROLE_ADMIN);
        String doctorToken = createUserAndIssueToken("doctor@cliniccare.test", RoleName.ROLE_DOCTOR);
        String patientToken = createUserAndIssueToken("patient.rbac@cliniccare.test", RoleName.ROLE_PATIENT);
        String receptionistToken = createUserAndIssueToken("reception@cliniccare.test", RoleName.ROLE_RECEPTIONIST);

        mockMvc.perform(get("/api/v1/test-rbac/admin").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/test-rbac/admin").header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(get("/api/v1/test-rbac/doctor").header(HttpHeaders.AUTHORIZATION, "Bearer " + doctorToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/test-rbac/doctor").header(HttpHeaders.AUTHORIZATION, "Bearer " + receptionistToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/test-rbac/receptionist").header(HttpHeaders.AUTHORIZATION, "Bearer " + receptionistToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/test-rbac/patient").header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken))
                .andExpect(status().isOk());
    }

    private String createUserAndIssueToken(String email, RoleName roleName) {
        Role role = roleRepository.findByName(roleName).orElseThrow();
        User user = userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode("Password123"))
                .fullName("RBAC User " + roleName.name())
                .enabled(true)
                .roles(Set.of(role))
                .build());
        return jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), List.of(roleName.name()));
    }

    private String extractCookieValue(String setCookieHeader, String name) {
        String prefix = name + "=";
        int start = setCookieHeader.indexOf(prefix);
        assertThat(start).isGreaterThanOrEqualTo(0);
        int end = setCookieHeader.indexOf(';', start);
        return end > start
                ? setCookieHeader.substring(start + prefix.length(), end)
                : setCookieHeader.substring(start + prefix.length());
    }

    @TestConfiguration
    static class RbacTestControllerConfig {

        @RestController
        @RequestMapping("/api/v1/test-rbac")
        static class RbacTestController {

            @GetMapping("/admin")
            @PreAuthorize("hasRole('ADMIN')")
            public String adminOnly() {
                return "admin-ok";
            }

            @GetMapping("/doctor")
            @PreAuthorize("hasRole('DOCTOR')")
            public String doctorOnly() {
                return "doctor-ok";
            }

            @GetMapping("/patient")
            @PreAuthorize("hasRole('PATIENT')")
            public String patientOnly() {
                return "patient-ok";
            }

            @GetMapping("/receptionist")
            @PreAuthorize("hasRole('RECEPTIONIST')")
            public String receptionistOnly() {
                return "receptionist-ok";
            }
        }
    }
}
