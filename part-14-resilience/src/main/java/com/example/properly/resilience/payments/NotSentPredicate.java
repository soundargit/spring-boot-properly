package com.example.properly.resilience.payments;

import java.lang.reflect.Method;
import java.net.ConnectException;
import org.springframework.resilience.retry.MethodRetryPredicate;
import org.springframework.web.client.HttpServerErrorException;

/** Retry only when the provider certainly did not take the payment. */
public class NotSentPredicate implements MethodRetryPredicate {

    @Override
    public boolean shouldRetry(Method method, Throwable failure) {
        return failure.getCause() instanceof ConnectException           // never reached the provider
                || failure instanceof HttpServerErrorException.ServiceUnavailable;  // provider said "not now"
    }
}
