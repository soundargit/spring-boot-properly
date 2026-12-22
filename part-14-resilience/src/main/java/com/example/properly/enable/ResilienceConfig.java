package com.example.properly.enable;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;

/** The one line Spring Boot does not add for you. Kept outside the apps' packages so tests can add it or leave it out. */
@Configuration(proxyBeanMethods = false)
@EnableResilientMethods
public class ResilienceConfig {
}
