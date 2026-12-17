package com.unlearnarc.security.admin;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.admin")
@Getter
@Setter
public class AdminProperties {
    private String email;
    private String password;
    /** When false the built-in admin login is refused and administrators must sign in with Combine. */
    private boolean staticLoginEnabled = false;
}
