package com.example.properly.testcache.suites.shared;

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

class PriceApiSpec extends ShopSpec {
    @Test void returnsThePrice() throws Exception { when(prices.basePricePence(7)).thenReturn(2000L); mvc.perform(get("/products/7/price")).andExpect(status().isOk()).andExpect(jsonPath("$.pricePence").value(1800)); }
    @Test void anotherProduct() throws Exception { when(prices.basePricePence(8)).thenReturn(300L); mvc.perform(get("/products/8/price")).andExpect(jsonPath("$.pricePence").value(270)); }
}
