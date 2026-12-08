package com.cliniccare.config;

import com.cliniccare.modules.auth.entity.Role;
import com.cliniccare.modules.auth.entity.User;
import com.cliniccare.modules.auth.enums.RoleName;
import com.cliniccare.modules.auth.repository.RoleRepository;
import com.cliniccare.modules.auth.repository.UserRepository;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Safely bootstraps an initial administrator account only when explicitly enabled via environment variables.
 * Never creates a default password in production.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapInitializer {

    private static final int MIN_ADMIN_PASSWORD_LENGTH = 12;

    private final AdminBootstrapProperties properties;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void bootstrapAdminIfConfigured() {
        if (!properties.isEnabled()) {
            return;
        }
        if (!StringUtils.hasText(properties.getEmail()) || !StringUtils.hasText(properties.getPassword())) {
            log.warn("Admin bootstrap is enabled but ADMIN_BOOTSTRAP_EMAIL or ADMIN_BOOTSTRAP_PASSWORD is missing. Skipping.");
            return;
        }
        if (properties.getPassword().length() < MIN_ADMIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "ADMIN_BOOTSTRAP_PASSWORD must be at least " + MIN_ADMIN_PASSWORD_LENGTH + " characters long");
        }

        String normalizedEmail = properties.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            log.info("Initial administrator account already exists. Skipping bootstrap.");
            return;
        }

        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN not found in database"));

        User adminUser = User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(properties.getPassword()))
                .fullName(StringUtils.hasText(properties.getFullName())
                        ? properties.getFullName().trim()
                        : "System Administrator")
                .enabled(true)
                .roles(Set.of(adminRole))
                .build();

        userRepository.save(adminUser);
        log.info("Initial administrator account created safely via environment configuration.");
    }
}
