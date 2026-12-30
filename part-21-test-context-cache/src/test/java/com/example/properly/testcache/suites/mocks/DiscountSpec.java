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

/** Mocks the price client and sets one property. */
@SpringBootTest
@TestPropertySource(properties = "shop.discount-percent=10")
class DiscountSpec {
    @MockitoBean PriceClient prices;
    @Autowired ProductService service;

    @Test void tenPercentOff() { when(prices.basePricePence(7)).thenReturn(2000L); assertThat(service.pricePence(7)).isEqualTo(1800); }
    @Test void roundsDown() { when(prices.basePricePence(7)).thenReturn(999L); assertThat(service.pricePence(7)).isEqualTo(899); }
}
