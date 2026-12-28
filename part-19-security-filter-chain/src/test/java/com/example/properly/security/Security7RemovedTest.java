package com.example.properly.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.SpringSecurityCoreVersion;

/** What Spring Security 7 removed from HttpSecurity: code that still calls these no longer compiles. */
class Security7RemovedTest {

    @Test
    void andAndAuthorizeRequestsAreGone() {
        List<String> names = Arrays.stream(HttpSecurity.class.getMethods()).map(Method::getName).distinct().toList();
        System.out.println("=== Spring Security " + SpringSecurityCoreVersion.getVersion() + ", HttpSecurity has:");
        for (String m : List.of("and", "authorizeRequests", "authorizeHttpRequests", "securityMatcher", "cors", "csrf")) {
            System.out.println("===   " + m + "(): " + names.contains(m));
        }
        assertThat(names).doesNotContain("and", "authorizeRequests").contains("authorizeHttpRequests");
    }
}
