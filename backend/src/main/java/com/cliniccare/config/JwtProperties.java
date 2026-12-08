package com.cliniccare.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "cliniccare.jwt")
public class JwtProperties {

    @NotBlank(message = "JWT secret must be configured via JWT_SECRET environment variable")
    private String secret;

    @Min(60000)
    private long accessExpirationMs = 900_000L;

    @Min(300000)
    private long refreshExpirationMs = 604_800_000L;

    private String issuer = "cliniccare-ai";
}
