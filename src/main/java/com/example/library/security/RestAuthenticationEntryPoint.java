package com.example.library.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.LocaleResolver;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Returns a localized JSON body (same format as ApiError) with status 401
 * when a request is not authenticated or the credentials are wrong.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger log =
            LoggerFactory.getLogger(RestAuthenticationEntryPoint.class);

    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    public RestAuthenticationEntryPoint(MessageSource messageSource,
                                        LocaleResolver localeResolver) {
        this.messageSource = messageSource;
        this.localeResolver = localeResolver;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        log.warn("Unauthorized request {} {} from {} ({})",
                request.getMethod(), request.getRequestURI(),
                request.getRemoteAddr(), authException.getClass().getSimpleName());

        String code = authException instanceof BadCredentialsException
                ? "error.auth.badCredentials"
                : "error.auth.required";

        Locale locale = localeResolver.resolveLocale(request);
        String error = messageSource.getMessage("error.http.401", null, "Unauthorized", locale);
        String message = messageSource.getMessage(code, null, code, locale);

        String body = "{"
                + "\"timestamp\":\"" + LocalDateTime.now() + "\","
                + "\"status\":401,"
                + "\"error\":\"" + escape(error) + "\","
                + "\"message\":\"" + escape(message) + "\","
                + "\"path\":\"" + escape(request.getRequestURI()) + "\","
                + "\"details\":[]"
                + "}";

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader("WWW-Authenticate", "Basic realm=\"Realm\"");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(body);
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
}
