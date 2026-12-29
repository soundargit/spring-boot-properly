package com.example.properly.jwtchains;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/** For an issuer that sends RFC 9068 access tokens (typ at+jwt): Spring Security's built-in profile validator. */
@Configuration
@Import(ResourceServerChain.class)
public class AccessTokenProfile {

    @Bean
    JwtDecoder jwtDecoder(@Value("${orders.jwt.jwk-set-uri}") String jwkSetUri, @Value("${orders.jwt.issuer}") String issuer) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).validateType(false).build();
        decoder.setJwtValidator(JwtValidators.createAtJwtValidator().issuer(issuer).audience("orders-api").build());
        return decoder;
    }
}
