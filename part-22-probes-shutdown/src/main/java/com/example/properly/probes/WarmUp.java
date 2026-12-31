package com.example.properly.probes;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * A three-second warm-up (filling a cache, say). shop.warm-up=post-construct runs it while the context starts;
 * shop.warm-up=runner runs it after the context has started; anything else skips it.
 */
@Component
public class WarmUp implements ApplicationRunner {
    private final String mode;

    WarmUp(@Value("${shop.warm-up:none}") String mode) {
        this.mode = mode;
    }

    @PostConstruct
    void duringStartup() throws InterruptedException {
        if (mode.equals("post-construct")) Thread.sleep(3000);
    }

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {
        if (mode.equals("runner")) Thread.sleep(3000);
    }
}
