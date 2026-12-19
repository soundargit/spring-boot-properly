package com.example.properly.cycles;

import static com.example.properly.cycles.Apps.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;

import com.example.properly.cycles.prototype.LookupQuoteService;
import com.example.properly.cycles.prototype.PriceQuote;
import com.example.properly.cycles.prototype.ProviderQuoteService;
import com.example.properly.cycles.prototype.QuoteService;

/** Problem 3: a prototype bean injected into a singleton is created once. */
class PrototypeTest {

    @Test
    void injectedDirectlyEveryQuoteSharesOneObject() {
        try (ConfigurableApplicationContext ctx = start(Apps.Prototype.class)) {
            QuoteService service = ctx.getBean(QuoteService.class);
            int before = PriceQuote.CREATED.get();
            PriceQuote first = service.quote(100);
            PriceQuote second = service.quote(250);
            show("direct, first quote total", first.totalPence());
            show("direct, second quote total", second.totalPence());
            show("direct, new PriceQuotes created by two quotes", PriceQuote.CREATED.get() - before);
            assertThat(second).isSameAs(first);
            assertThat(second.totalPence()).isEqualTo(350);     // the first customer's line is in the second quote
            assertThat(PriceQuote.CREATED.get() - before).isZero();
        }
    }

    @Test
    void anObjectProviderGivesANewOneEachTime() {
        try (ConfigurableApplicationContext ctx = start(Apps.Prototype.class)) {
            ProviderQuoteService service = ctx.getBean(ProviderQuoteService.class);
            PriceQuote first = service.quote(100);
            PriceQuote second = service.quote(250);
            show("ObjectProvider, totals", first.totalPence() + " and " + second.totalPence());
            assertThat(second).isNotSameAs(first);
            assertThat(second.totalPence()).isEqualTo(250);
        }
    }

    @Test
    void aLookupMethodGivesANewOneEachTime() {
        try (ConfigurableApplicationContext ctx = start(Apps.Prototype.class)) {
            LookupQuoteService service = ctx.getBean(LookupQuoteService.class);
            PriceQuote first = service.quote(100);
            PriceQuote second = service.quote(250);
            show("@Lookup, totals", first.totalPence() + " and " + second.totalPence());
            show("@Lookup, service class", service.getClass().getName());
            assertThat(second).isNotSameAs(first);
            assertThat(second.totalPence()).isEqualTo(250);
        }
    }
}
