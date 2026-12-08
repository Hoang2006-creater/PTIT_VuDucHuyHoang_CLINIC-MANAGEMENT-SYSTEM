package com.cliniccare.modules.ai.config;

import com.cliniccare.modules.ai.provider.AiProvider;
import com.cliniccare.modules.ai.provider.DisabledAiProvider;
import com.cliniccare.modules.ai.provider.MockAiProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class AiConfig {

    @Bean
    @ConditionalOnMissingBean(AiProvider.class)
    public AiProvider aiProvider(AiProperties aiProperties) {
        if (!aiProperties.isEnabled()) {
            log.info("ClinicCare AI module is disabled (AI_ENABLED=false). Registering DisabledAiProvider.");
            return new DisabledAiProvider();
        }
        if ("mock".equalsIgnoreCase(aiProperties.getProvider())) {
            log.info("ClinicCare AI module is running with MockAiProvider for technical testing.");
            return new MockAiProvider();
        }
        log.warn("ClinicCare AI provider '{}' is not implemented in Base Project. Falling back to DisabledAiProvider.",
                aiProperties.getProvider());
        return new DisabledAiProvider();
    }
}
