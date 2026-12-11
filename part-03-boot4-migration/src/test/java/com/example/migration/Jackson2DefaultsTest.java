package com.example.migration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tools.jackson.databind.json.JsonMapper;

/** The migration switch: Jackson 3, configured to behave like Boot 3's Jackson 2. */
@SpringBootTest(properties = "spring.jackson.use-jackson2-defaults=true")
class Jackson2DefaultsTest {

    @Autowired JsonMapper json;

    @Test
    void declarationOrderAndEnumNamesAreBack() {
        String out = json.writeValueAsString(new Payment("PAY-1", 2500, "GBP", Status.SETTLED));
        System.out.println("Jackson 2 defaults: " + out);
        assertThat(out).isEqualTo("{\"reference\":\"PAY-1\",\"amount\":2500,\"currency\":\"GBP\",\"status\":\"SETTLED\"}");
    }

    @Test
    void setterBeansKeepDeclarationOrder() {
        String out = json.writeValueAsString(Invoice.of("INV-7", 4200, "GBP"));
        System.out.println("Jackson 2 defaults, setter bean: " + out);
        assertThat(out).isEqualTo("{\"number\":\"INV-7\",\"total\":4200,\"currency\":\"GBP\"}");
    }

    @Test
    void nullForAPrimitiveBecomesZero() {
        Payment p = json.readValue("{\"reference\":\"PAY-1\",\"amount\":null}", Payment.class);
        assertThat(p.getAmount()).isZero();
    }
}
