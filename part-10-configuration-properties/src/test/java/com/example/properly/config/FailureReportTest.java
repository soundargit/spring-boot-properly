package com.example.properly.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** What the real application prints when its configuration is wrong. */
@ExtendWith(OutputCaptureExtension.class)
class FailureReportTest {

    @Test
    void invalidValuesGetAReportThatNamesTheProperty(CapturedOutput output) {
        start("--payments.api-key=", "--payments.timeout=5");
        String out = output.getOut() + output.getErr();
        print(out);
        assertThat(out).contains("APPLICATION FAILED TO START")
                .contains("Property: payments.apiKey")                   // camelCase here...
                .contains("Origin: \"payments.api-key\" from property source")  // ...as written here
                .contains("Reason: must not be blank")
                .contains("Property: payments.timeout")
                .contains("Reason: must be longer than or equal to 1 second")
                .contains("Update your application's configuration");
    }

    @Test
    void aTypoGetsAReportToo(CapturedOutput output) {
        start("--payments.retry.max-attemps=5");
        String out = output.getOut() + output.getErr();
        print(out);
        assertThat(out).contains("APPLICATION FAILED TO START")
                .contains("Property: payments.retry.max-attemps")
                .contains("Reason: The elements [payments.retry.max-attemps] were left unbound.");
    }

    private static void start(String... args) {
        Throwable t = catchThrowable(() -> new SpringApplicationBuilder(PaymentsApplication.class)
                .properties("spring.main.web-application-type=none").run(args).close());
        assertThat(t).isNotNull();
    }

    private static void print(String out) {
        int i = out.indexOf("***************************");
        if (i >= 0) {
            out.substring(i).lines().limit(28).forEach(l -> System.out.println("=== report: " + l));
        }
    }
}
