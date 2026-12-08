package com.cliniccare.modules.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Full Spring Boot web + security + Flyway + JPA validation test running in H2 MySQL-compatibility mode
 * so auth, RBAC, Swagger, Actuator health, and AI_ENABLED=false startup can be verified even without Docker.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:cliniccare_ctx_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "management.health.redis.enabled=false",
        "springdoc.api-docs.enabled=true",
        "springdoc.swagger-ui.enabled=true"
})
@Import(AuthFlowAndSecurityContextTest.RoleTestEndpointsConfig.class)
class AuthFlowAndSecurityContextTest {

    @MockitoBean
    private LettuceConnectionFactory redisConnectionFactory;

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

    @Test
    void contextStartsWithFlywayMigrationsHealthUpSwaggerAndAiDisabled() throws Exception {
        assertThat(roleRepository.findByName(RoleName.ROLE_ADMIN)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_DOCTOR)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_PATIENT)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_RECEPTIONIST)).isPresent();

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("ClinicCare AI API"));
    }

    @Test
    void registerLoginRefreshRotationLogoutAndAiStatusWorkEndToEnd() throws Exception {
        String registerPayload = """
                {
                  "fullName": "Le Thi Hoa",
                  "email": "hoa.le@cliniccare.test",
                  "password": "Password123",
                  "phoneNumber": "0909888777",
                  "role": "ROLE_ADMIN"
                }
                """;

        mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.roles[0]").value("ROLE_PATIENT"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());

        String loginPayload = """
                {
                  "email": "hoa.le@cliniccare.test",
                  "password": "Password123"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String accessToken = loginJson.path("data").path("accessToken").asText();
        String rawRefresh1 = extractCookieValue(
                loginResult.getResponse().getHeader(HttpHeaders.SET_COOKIE),
                "cliniccare_refresh_token"
        );

        mockMvc.perform(get(AppConstants.AUTH_BASE_PATH + "/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("hoa.le@cliniccare.test"));

        mockMvc.perform(get(AppConstants.AI_BASE_PATH + "/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false))
                .andExpect(jsonPath("$.data.provider").value("disabled"));

        MvcResult refreshResult = mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/refresh")
                        .cookie(new Cookie("cliniccare_refresh_token", rawRefresh1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        String rawRefresh2 = extractCookieValue(
                refreshResult.getResponse().getHeader(HttpHeaders.SET_COOKIE),
                "cliniccare_refresh_token"
        );
        assertThat(rawRefresh2).isNotEqualTo(rawRefresh1);

        // Reuse of rotated token must fail and revoke active sessions
        mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/refresh")
                        .cookie(new Cookie("cliniccare_refresh_token", rawRefresh1)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("REFRESH_TOKEN_INVALID"));

        // Logout clears cookie
        mockMvc.perform(post(AppConstants.AUTH_BASE_PATH + "/logout")
                        .cookie(new Cookie("cliniccare_refresh_token", rawRefresh2)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));
    }

    @Test
    void rbacEnforcesAllFourRolesAndRejectsUnauthorizedRequests() throws Exception {
        mockMvc.perform(get(AppConstants.AUTH_BASE_PATH + "/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        String adminToken = createUserToken("ctx.admin@cliniccare.test", RoleName.ROLE_ADMIN);
        String doctorToken = createUserToken("ctx.doctor@cliniccare.test", RoleName.ROLE_DOCTOR);
        String patientToken = createUserToken("ctx.patient@cliniccare.test", RoleName.ROLE_PATIENT);
        String receptionistToken = createUserToken("ctx.reception@cliniccare.test", RoleName.ROLE_RECEPTIONIST);

        mockMvc.perform(get("/api/v1/ctx-rbac/admin").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/ctx-rbac/admin").header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(get("/api/v1/ctx-rbac/doctor").header(HttpHeaders.AUTHORIZATION, "Bearer " + doctorToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/ctx-rbac/doctor").header(HttpHeaders.AUTHORIZATION, "Bearer " + receptionistToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/ctx-rbac/receptionist").header(HttpHeaders.AUTHORIZATION, "Bearer " + receptionistToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/ctx-rbac/patient").header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken))
                .andExpect(status().isOk());
    }

    private String createUserToken(String email, RoleName roleName) {
        Role role = roleRepository.findByName(roleName).orElseThrow();
        User user = userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode("Password123"))
                .fullName("User " + roleName.name())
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
    static class RoleTestEndpointsConfig {

        @RestController
        @RequestMapping("/api/v1/ctx-rbac")
        static class CtxRbacController {

            @GetMapping("/admin")
            @PreAuthorize("hasRole('ADMIN')")
            public String admin() {
                return "ok";
            }

            @GetMapping("/doctor")
            @PreAuthorize("hasRole('DOCTOR')")
            public String doctor() {
                return "ok";
            }

            @GetMapping("/patient")
            @PreAuthorize("hasRole('PATIENT')")
            public String patient() {
                return "ok";
            }

            @GetMapping("/receptionist")
            @PreAuthorize("hasRole('RECEPTIONIST')")
            public String receptionist() {
                return "ok";
            }
        }
    }
}
