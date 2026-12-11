package com.example.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.json.JsonMapper;

/** What Boot 4's auto-configured Jackson 3 JsonMapper does with Boot 3-era code. */
@SpringBootTest
class Jackson3DefaultsTest {

    @Autowired JsonMapper json;

    @Test
    void bootConfiguresAJackson3JsonMapper() {
        assertThat(json.getClass().getName()).isEqualTo("tools.jackson.databind.json.JsonMapper");
    }

    @Test
    void setterBeansAreSortedAlphabetically() {
        String out = json.writeValueAsString(Invoice.of("INV-7", 4200, "GBP"));
        System.out.println("Boot 4, setter bean: " + out);
        assertThat(out).isEqualTo("{\"currency\":\"GBP\",\"number\":\"INV-7\",\"total\":4200}");
    }

    @Test
    void constructorPropertiesKeepDeclarationOrder() {
        String out = json.writeValueAsString(new Payment("PAY-1", 2500, "GBP", Status.SETTLED));
        System.out.println("Boot 4, constructor properties: " + out);
        assertThat(out).isEqualTo("{\"reference\":\"PAY-1\",\"amount\":2500,\"currency\":\"GBP\",\"status\":\"Settled\"}");
    }

    @Test
    void enumsAreWrittenWithToString() {
        assertThat(json.writeValueAsString(Status.SETTLED)).isEqualTo("\"Settled\"");
    }

    @Test
    void enumsAreReadWithToString() {
        assertThat(json.readValue("\"Settled\"", Status.class)).isEqualTo(Status.SETTLED);
        assertThatThrownBy(() -> json.readValue("\"SETTLED\"", Status.class))
                .isInstanceOf(MismatchedInputException.class);
    }

    @Test
    void nullForAPrimitiveFails() {
        assertThatThrownBy(() -> json.readValue("{\"reference\":\"PAY-1\",\"amount\":null}", Payment.class))
                .isInstanceOf(MismatchedInputException.class);
    }

    @Test
    void recordsKeepDeclarationOrder() {
        String out = json.writeValueAsString(new Refund("REF-1", 900, "GBP"));
        System.out.println("Jackson 3 record: " + out);
        assertThat(out).isEqualTo("{\"reference\":\"REF-1\",\"amount\":900,\"currency\":\"GBP\"}");
    }

    @Test
    void notABreak_datesWereAlreadyIsoInBoot3() {
        assertThat(json.writeValueAsString(Map.of("on", LocalDate.of(2026, 12, 11))))
                .isEqualTo("{\"on\":\"2026-12-11\"}");
    }

    @Test
    void notABreak_unknownPropertiesAreIgnored() {
        Payment p = json.readValue("{\"reference\":\"PAY-1\",\"amount\":1,\"extra\":true}", Payment.class);
        assertThat(p.getReference()).isEqualTo("PAY-1");
    }
}
