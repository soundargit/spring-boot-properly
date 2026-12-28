package com.example.properly.chains;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** CORS configured in Spring MVC only; the security chain is BasicChain and knows nothing about CORS. */
@Configuration
@Import(BasicChain.class)
public class CorsMvcOnly implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins("http://localhost:3000").allowedMethods("GET", "POST").allowCredentials(true);
    }
}
