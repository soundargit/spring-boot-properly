package com.example.properly.chains;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/** BasicChain plus method security, so @PreAuthorize and @PostAuthorize run. */
@Configuration
@EnableMethodSecurity
@Import(BasicChain.class)
public class MethodSecurityChain {}
