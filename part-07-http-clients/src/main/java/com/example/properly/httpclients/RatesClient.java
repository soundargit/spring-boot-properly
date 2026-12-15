package com.example.properly.httpclients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/** An HTTP service interface: Spring writes the client for you. */
@HttpExchange
public interface RatesClient {

    @GetExchange("/rates/{currency}")
    Rate rate(@PathVariable String currency);

    @GetExchange("/slow")
    String slow();
}
