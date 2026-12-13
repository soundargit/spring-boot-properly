package com.example.properly.autoconfig.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Component scanning covers this package only. The greeting and clock packages are found
// through META-INF/spring/...AutoConfiguration.imports, the way a library's would be.
@SpringBootApplication
public class AutoConfigApplication {
    public static void main(String[] args) {
        SpringApplication.run(AutoConfigApplication.class, args);
    }
}
