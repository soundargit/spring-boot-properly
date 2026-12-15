package com.example.properly.httpclients;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.core.SpringVersion;
import org.springframework.web.client.RestTemplate;

class DeprecationTest {

    @SuppressWarnings("removal")
    @Test
    void restTemplateIsDeprecatedForRemovalInSpring71() {
        Deprecated d = RestTemplate.class.getAnnotation(Deprecated.class);
        System.out.println("=== Spring Framework " + SpringVersion.getVersion() + ": RestTemplate " + d);
        assertThat(d).isNotNull();
        assertThat(d.since()).isEqualTo("7.1");
        assertThat(d.forRemoval()).isTrue();
    }
}
