# Spring Boot, Properly

Runnable tests behind every part of **Spring Boot, Properly**, an article series on how Spring Boot really behaves in production.

Each article makes claims about Spring's behaviour: a transaction that never starts, a pool that deadlocks, a cache that never expires. Each folder here holds the small project that proves those claims with JUnit tests. If Spring changes the behaviour in a later release, the build fails and the article gets updated.

- **Spring Boot** 4.2.0 (Spring Framework 7.1)
- **Java** 21 and 25, both tested in CI
- **Database** H2 in memory, so nothing to install

## The parts

| Part | Article | Code |
|---|---|---|
| 1 | [Spring @Transactional Not Working? 5 Silent Reasons, Proven With Tests](https://medium.com/@contactsogi/your-transactional-is-being-ignored-and-nothing-will-tell-you-e94f9ac8d499) | [`part-01-transactional`](part-01-transactional) |
| 2 | [Spring @Transactional Not Rolling Back? 3 Exceptions That Commit Anyway](https://medium.com/@contactsogi/spring-transactional-not-rolling-back-3-exceptions-that-commit-anyway-fe4980d07747) | [`part-02-rollback-rules`](part-02-rollback-rules) |
| 3 | [Spring Boot 3 to 4 Migration: What Breaks First, and How to Fix It](https://medium.com/@contactsogi/spring-boot-3-to-4-migration-what-breaks-first-and-how-to-fix-it-31da613921dc) | [`part-03-boot4-migration`](part-03-boot4-migration) |
| 4 | [The N+1 Query Problem in Spring Boot: Catch It With One Test](https://medium.com/@contactsogi/the-n-1-query-problem-in-spring-boot-catch-it-with-one-test-1f5d08fd163f) | [`part-04-n-plus-one`](part-04-n-plus-one) |
| 5 | [How Spring Boot Auto-Configuration Really Works, and How to Debug It](https://medium.com/@contactsogi/how-spring-boot-auto-configuration-really-works-and-how-to-debug-it-2fdbacc33978) | [`part-05-auto-configuration`](part-05-auto-configuration), [`part-05-flyway-starter`](part-05-flyway-starter) |
| 6 | [Spring Boot Validation Errors Returning 500? Fix Them With ProblemDetail](https://medium.com/@contactsogi/spring-boot-validation-errors-returning-500-fix-them-with-problemdetail-216ddfe84da4) | [`part-06-validation`](part-06-validation) |
| 7 | [RestTemplate Is Deprecated in Spring 7.1: What to Use Instead](https://medium.com/@contactsogi/resttemplate-is-deprecated-in-spring-7-1-what-to-use-instead-6502c72009c7) | [`part-07-http-clients`](part-07-http-clients) |
| 8 | [Spring Boot LazyInitializationException: Fix It Without open-in-view](https://medium.com/@contactsogi/spring-boot-lazyinitializationexception-fix-it-without-open-in-view-b1b37995f71f) | [`part-08-open-in-view`](part-08-open-in-view) |
| 9 | [HikariCP Connection Is Not Available? 3 Causes in Spring Boot](https://medium.com/@contactsogi/hikaricp-connection-is-not-available-3-causes-in-spring-boot-854f748ced28) | [`part-09-connection-pool`](part-09-connection-pool) |
| 10 | [Spring Boot @ConfigurationProperties vs @Value: Make Typos Fail at Startup](https://medium.com/@contactsogi/spring-boot-configurationproperties-vs-value-make-typos-fail-at-startup-4409b68dc775) | [`part-10-configuration-properties`](part-10-configuration-properties) |
| 11 | [Spring Circular Dependency Error: Why Boot Refuses It and How to Fix It](https://medium.com/@contactsogi/spring-circular-dependency-error-why-boot-refuses-it-and-how-to-fix-it-28b24509daed) | [`part-11-circular-dependencies`](part-11-circular-dependencies) |
| 12 | [Spring @Async Losing Your Trace ID? And Why @Scheduled Runs on Every Pod](https://medium.com/@contactsogi/spring-async-losing-your-trace-id-and-why-scheduled-runs-on-every-pod-f51ce8b554d7) | [`part-12-async-scheduled`](part-12-async-scheduled) |
| 13 | [Spring @Cacheable Pitfalls: The Cache That Never Expires](https://medium.com/@contactsogi/spring-cacheable-pitfalls-the-cache-that-never-expires-dfb90b02927e) | [`part-13-caching`](part-13-caching) |
| 14 | [Spring 7 Has @Retryable Built In. Do You Still Need Resilience4j?](https://medium.com/@contactsogi/spring-7-has-retryable-built-in-do-you-still-need-resilience4j-a29da0368005) | [`part-14-resilience`](part-14-resilience) |
| 15 | [API Versioning in Spring Boot 4: The Built-In Way, and 4 Traps](https://medium.com/@contactsogi/api-versioning-in-spring-boot-4-the-built-in-way-and-4-traps-37becf8ff807) | [`part-15-api-versioning`](part-15-api-versioning) |
| 16 | [Spring @TransactionalEventListener: Why Your Events Get Lost](https://medium.com/@contactsogi/spring-transactionaleventlistener-why-your-events-get-lost-9dcee61ba4f5) | [`part-16-events`](part-16-events), [`part-16-modulith`](part-16-modulith) |
| 17 | [Spring JPA Optimistic Locking: Why the @Version Column Isn't Enough](https://medium.com/@contactsogi/spring-jpa-optimistic-locking-why-the-version-column-isnt-enough-1e1dadfafb4c) | [`part-17-optimistic-locking`](part-17-optimistic-locking) |
| 18 | [Spring Data Pagination Slow on Deep Pages? Keyset Has a Catch Too](https://medium.com/@contactsogi/spring-data-pagination-slow-on-deep-pages-keyset-has-a-catch-too-0f2af09bc732) | [`part-18-pagination`](part-18-pagination) |
| 19 | [Spring Security 7 Filter Chain Explained: One Request, Every Filter](https://medium.com/@contactsogi/spring-security-7-filter-chain-explained-one-request-every-filter-33e3bea7f86d) | [`part-19-security-filter-chain`](part-19-security-filter-chain) |
| 20 | [JWT Validation in Spring Boot: The Checks Most Tutorials Skip](https://medium.com/@contactsogi/jwt-validation-in-spring-boot-the-checks-most-tutorials-skip-efd1747938a4) | [`part-20-jwt-resource-server`](part-20-jwt-resource-server) |
| 21 | [Why Your Spring Boot Tests Are Slow: The Context Cache Explained](https://medium.com/@contactsogi/why-your-spring-boot-tests-are-slow-the-context-cache-explained-1a1a8a0a5023) | [`part-21-test-context-cache`](part-21-test-context-cache) |
| 22 | [Spring Boot Liveness vs Readiness: The Probe That Restarts Every Pod](https://medium.com/@contactsogi/spring-boot-liveness-vs-readiness-the-probe-that-restarts-every-pod-c8ee64155250) | [`part-22-probes-shutdown`](part-22-probes-shutdown) |
| 23 | [Spring Boot 4 Observability: Why 9 in 10 Traces Never Arrive](https://medium.com/@contactsogi/spring-boot-4-observability-why-9-in-10-traces-never-arrive-e0de6407ca31) | [`part-23-observability`](part-23-observability) |

More parts are added as each article is published.

## Run it

```bash
git clone https://github.com/soundargit/spring-boot-properly.git
cd spring-boot-properly
mvn test                                  # every part
mvn test -pl part-01-transactional        # one part
```

Each module's `application.properties` turns on the transaction logging the article describes, so the test output shows when the proxy starts a transaction, and when it doesn't.

## Licence

Apache License 2.0. See [LICENSE](LICENSE).
