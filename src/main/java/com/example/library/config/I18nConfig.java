package com.example.library.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

@Configuration
public class I18nConfig {

    public static final Locale GEORGIAN = Locale.forLanguageTag("ka");

    /**
     * Picks the language from the Accept-Language header.
     * Supported: ka (primary, default) and en. Anything else falls back to ka.
     */
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(List.of(GEORGIAN, Locale.ENGLISH));
        resolver.setDefaultLocale(GEORGIAN);
        return resolver;
    }

    /**
     * Bean Validation reads its messages (e.g. {author.name.required})
     * from messages*.properties, in the language of the current request.
     */
    @Bean
    public LocalValidatorFactoryBean validator(MessageSource messageSource) {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setValidationMessageSource(messageSource);
        return validator;
    }
}
