package com.example.properly.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/** The configuration processor wrote metadata, which is what lets the IDE flag a misspelled key. */
class MetadataTest {

    @Test
    void theProcessorDescribedEveryProperty() throws Exception {
        String json = null;
        for (java.net.URL url : java.util.Collections.list(
                getClass().getClassLoader().getResources("META-INF/spring-configuration-metadata.json"))) {
            try (InputStream in = url.openStream()) {
                String candidate = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                if (candidate.contains("\"com.example.properly.config.PaymentProperties\"")) {
                    json = candidate;
                }
            }
        }
        assertThat(json).as("metadata for PaymentProperties (is the processor in annotationProcessorPaths?)").isNotNull();
        {
            System.out.println("=== metadata: " + json.replaceAll("\\s+", " "));
            assertThat(json).contains("\"payments.api-key\"").contains("\"payments.timeout\"")
                    .contains("\"payments.retry.max-attempts\"");
        }
    }
}
