package com.example.properly.versioning.deprecation;

import java.net.URI;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.accept.StandardApiVersionDeprecationHandler;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Tells clients of version 1.0 that it is deprecated, and when it will stop working. */
@Configuration(proxyBeanMethods = false)
public class ApiVersionConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        StandardApiVersionDeprecationHandler handler = new StandardApiVersionDeprecationHandler();
        handler.configureVersion("1.0")
                .setDeprecationDate(ZonedDateTime.of(2026, 12, 1, 0, 0, 0, 0, ZoneOffset.UTC))
                .setDeprecationLink(URI.create("https://api.example.com/docs/migrate-to-v2"))
                .setSunsetDate(ZonedDateTime.of(2027, 6, 30, 0, 0, 0, 0, ZoneOffset.UTC))
                .setSunsetLink(URI.create("https://api.example.com/docs/v1-sunset"));
        configurer.setDeprecationHandler(handler);
    }
}
