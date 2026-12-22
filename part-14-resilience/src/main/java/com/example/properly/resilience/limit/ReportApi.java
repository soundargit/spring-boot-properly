package com.example.properly.resilience.limit;

import java.util.List;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.ConcurrencyLimit.ThrottlePolicy;
import org.springframework.stereotype.Component;

/** A downstream that can handle 5 requests at a time. */
@Component
public class ReportApi {

    private final InFlight blocking = new InFlight();
    private final InFlight rejecting = new InFlight();

    @ConcurrencyLimit(5)                                     // extra callers wait
    public void generate() { blocking.run(200); }

    @ConcurrencyLimit(limit = 5, policy = ThrottlePolicy.REJECT)   // extra callers fail at once
    public void generateOrReject() { rejecting.run(200); }

    public int maxInFlight() { return blocking.max(); }
    public List<Long> starts() { return blocking.starts(); }
    public int maxInFlightRejecting() { return rejecting.max(); }
}
