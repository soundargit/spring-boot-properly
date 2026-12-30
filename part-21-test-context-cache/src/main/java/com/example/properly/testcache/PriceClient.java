package com.example.properly.testcache;

import org.springframework.stereotype.Component;

/** Stands in for a call to a remote pricing service, which is why tests like to mock it. */
@Component
public class PriceClient {
    public long basePricePence(long productId) {
        return 1000 + productId;
    }
}
