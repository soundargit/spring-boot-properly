package com.example.properly.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.client.RestClient;

/**
 * Problem 4: the API key lives in application.properties, so it lives in Git.
 * The fix reads it from a mounted secret: a directory with one file per property,
 * which is how Kubernetes mounts a Secret as a volume.
 */
@ExtendWith(OutputCaptureExtension.class)
class SecretsTest {

    @TempDir Path secrets;

    @Test
    void aMountedSecretBeatsTheCommittedKey() throws Exception {
        Files.writeString(secrets.resolve("payments.api-key"), "s3cr3t-from-the-mount\n");   // echo adds a newline
        try (ConfigurableApplicationContext ctx = start("--spring.config.import=optional:configtree:" + secrets + "/")) {
            String key = ctx.getBean(PaymentProperties.class).apiKey();
            System.out.println("=== api key from configtree: '" + key + "'");
            assertThat(key).isEqualTo("s3cr3t-from-the-mount");     // the trailing newline is gone
        }
    }

    @Test
    void withNoKeyInTheFilesAndNoSecretMountedTheAppDoesNotStart(CapturedOutput output) {
        Throwable t = catchThrowable(() -> start("--spring.config.location=classpath:/no-key.properties",
                "--spring.config.import=optional:configtree:" + secrets + "/").close());
        assertThat(t).isNotNull();
        assertThat(output.getOut() + output.getErr()).contains("Property: payments.apiKey").contains("Reason: must not be blank");
    }

    @Test
    void theEnvEndpointNamesTheSecretFileButNotTheSecret() throws Exception {
        Files.writeString(secrets.resolve("payments.api-key"), "s3cr3t-from-the-mount");
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(PaymentsApplication.class).run(
                "--server.port=0", "--management.endpoints.web.exposure.include=env",
                "--spring.config.import=optional:configtree:" + secrets + "/")) {
            String port = ctx.getEnvironment().getProperty("local.server.port");
            String body = RestClient.create("http://localhost:" + port).get()
                    .uri("/actuator/env/payments.api-key").retrieve().body(String.class);
            System.out.println("=== /actuator/env/payments.api-key: " + body);
            assertThat(body).contains("Config tree").contains("payments.api-key").contains("******")
                    .doesNotContain("s3cr3t");
        }
    }

    private static ConfigurableApplicationContext start(String... args) {
        String[] all = new String[args.length + 1];
        all[0] = "--spring.main.web-application-type=none";
        System.arraycopy(args, 0, all, 1, args.length);
        return new SpringApplicationBuilder(PaymentsApplication.class).run(all);
    }
}
