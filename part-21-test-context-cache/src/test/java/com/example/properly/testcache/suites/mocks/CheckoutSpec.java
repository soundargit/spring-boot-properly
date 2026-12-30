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

/** Mocks both. */
@SpringBootTest
class CheckoutSpec {
    @MockitoBean PriceClient prices;
    @MockitoBean EmailSender email;
    @Autowired ProductService service;

    @Test void emailsThePrice() { when(prices.basePricePence(7)).thenReturn(500L); service.checkout("bob@example.com", 7); verify(email).send("bob@example.com", "You bought product 7 for 500p"); }
    @Test void emailsOnce() { service.checkout("bob@example.com", 7); verify(email).send(anyString(), anyString()); }
}
