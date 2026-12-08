package com.cliniccare.modules.ai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "cliniccare.ai")
public class AiProperties {

    private boolean enabled = false;
    private String provider = "";
    private String apiKey = "";
    private String model = "";
    private long timeoutMs = 30_000L;
    private int maxInputLength = 2000;
}
