package com.cliniccare.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "cliniccare.cookie")
public class CookieProperties {

    private String refreshTokenName = "cliniccare_refresh_token";
    private boolean secure = false;
    private String sameSite = "Lax";
    private String path = "/api/v1/auth";
}
