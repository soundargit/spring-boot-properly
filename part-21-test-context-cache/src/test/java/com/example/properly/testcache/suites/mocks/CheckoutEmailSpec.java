package com.example.properly.testcache.suites.mocks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.properly.testcache.EmailSender;
import com.example.properly.testcache.PriceClient;
import com.example.properly.testcache.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Mocks the email sender. */
@SpringBootTest
class CheckoutEmailSpec {
    @MockitoBean EmailSender email;
    @Autowired ProductService service;

    @Test void sendsAnEmail() { service.checkout("ada@example.com", 7); verify(email).send(anyString(), anyString()); }
    @Test void mentionsTheProduct() { service.checkout("ada@example.com", 9); verify(email).send("ada@example.com", "You bought product 9 for 1009p"); }
}
