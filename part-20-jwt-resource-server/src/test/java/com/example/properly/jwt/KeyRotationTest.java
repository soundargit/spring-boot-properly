package com.example.properly.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.jwtchains.RateLimitedKeys;
import com.example.properly.jwtchains.StrictDecoder;
import com.nimbusds.jose.jwk.RSAKey;
import org.junit.jupiter.api.Test;

/** Problem 5: how the decoder fetches the issuer's keys, measured at the stub's /jwks endpoint. */
class KeyRotationTest {

    record Result(int unknownKidFetches, long lateKeyAcceptedAfterMs, int removedKeyStatus) {}

    static Result rotate(Class<?> config) throws Exception {
        String name = config.getSimpleName();
        try (Issuer issuer = new Issuer();
             Api api = Api.start(config, "orders.jwt.jwk-set-uri=" + issuer.url + "/jwks", "orders.jwt.issuer=" + issuer.url)) {
            api.get("/api/me", issuer.token(issuer.key1, c -> {}));
            api.get("/api/me", issuer.token(issuer.key1, c -> {}));
            System.out.println("=== " + name + ": two requests with key-1 -> /jwks fetched " + issuer.jwksFetches.get() + " time(s)");

            RSAKey key2 = Issuer.newKey("key-2");
            issuer.published.add(key2);
            int before = issuer.jwksFetches.get();
            Api.Resp r = api.get("/api/me", issuer.token(key2, c -> {}));
            System.out.println("=== " + name + ": key-2 published, first token signed with it -> " + r.status()
                    + ", /jwks fetched " + (issuer.jwksFetches.get() - before) + " more time(s)");

            before = issuer.jwksFetches.get();
            for (int i = 0; i < 20; i++) api.get("/api/me", issuer.token(Issuer.newKey("made-up-" + i), c -> {}));
            int unknown = issuer.jwksFetches.get() - before;
            System.out.println("=== " + name + ": 20 tokens with made-up kids -> 20 x 401, /jwks fetched " + unknown + " time(s)");

            RSAKey key3 = Issuer.newKey("key-3");
            Api.Resp early = api.get("/api/me", issuer.token(key3, c -> {}));
            issuer.published.add(key3);
            long t0 = System.currentTimeMillis();
            long acceptedAfter = -1;
            StringBuilder tries = new StringBuilder();
            for (int i = 0; i < 9 && acceptedAfter < 0; i++) {
                long at = System.currentTimeMillis() - t0;
                int s = api.get("/api/me", issuer.token(key3, c -> {})).status();
                tries.append(tries.isEmpty() ? "" : ", ").append("+").append(at / 1000).append(" s: ").append(s);
                if (s == 200) acceptedAfter = at; else Thread.sleep(5000);
            }
            System.out.println("=== " + name + ": token signed with key-3 before it was published -> " + early.status()
                    + "; after publishing, tried every 5 s: " + tries);

            issuer.published.remove(issuer.key1);
            Api.Resp removed = api.get("/api/me", issuer.token(issuer.key1, c -> {}));
            System.out.println("=== " + name + ": key-1 removed from /jwks, token signed with it -> " + removed.status());
            return new Result(unknown, acceptedAfter, removed.status());
        }
    }

    @Test
    void springsDefaultKeySource() throws Exception {
        Result r = rotate(StrictDecoder.class);
        assertThat(r.unknownKidFetches()).isEqualTo(20);
        assertThat(r.lateKeyAcceptedAfterMs()).isBetween(0L, 4_000L);
        assertThat(r.removedKeyStatus()).isEqualTo(200);
    }

    @Test
    void nimbusRateLimitedKeySource() throws Exception {
        Result r = rotate(RateLimitedKeys.class);
        assertThat(r.unknownKidFetches()).isLessThanOrEqualTo(1);
        assertThat(r.lateKeyAcceptedAfterMs()).isGreaterThan(20_000L);
        assertThat(r.removedKeyStatus()).isEqualTo(200);
    }
}
