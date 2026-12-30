package com.example.library.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Logs authentication results. Only the username is logged,
 * never the password or any credentials.
 */
@Component
public class SecurityEventLogger {

    private static final Logger log =
            LoggerFactory.getLogger(SecurityEventLogger.class);

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        log.debug("Authentication successful for user '{}'",
                event.getAuthentication().getName());
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Authentication failed for user '{}': {}",
                event.getAuthentication().getName(),
                event.getException().getClass().getSimpleName());
    }
}
