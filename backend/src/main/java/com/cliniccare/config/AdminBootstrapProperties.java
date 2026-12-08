package com.cliniccare.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "cliniccare.admin-bootstrap")
public class AdminBootstrapProperties {

    private boolean enabled = false;
    private String email;
    private String password;
    private String fullName = "System Administrator";
}
