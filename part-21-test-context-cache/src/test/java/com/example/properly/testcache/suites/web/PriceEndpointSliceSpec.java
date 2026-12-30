package com.example.properly.testcache.suites.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.properly.testcache.ProductController;
import com.example.properly.testcache.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** The same controller test as a web slice: Spring MVC and this one controller, its service mocked. */
@WebMvcTest(ProductController.class)
class PriceEndpointSliceSpec {
    @MockitoBean ProductService service;
    @Autowired MockMvc mvc;

    @Test void returnsThePrice() throws Exception { when(service.pricePence(7)).thenReturn(2000L); mvc.perform(get("/products/7/price")).andExpect(status().isOk()).andExpect(jsonPath("$.pricePence").value(2000)); }
}
