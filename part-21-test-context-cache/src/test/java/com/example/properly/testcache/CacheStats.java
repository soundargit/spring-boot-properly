package com.example.properly.testcache;

import java.lang.reflect.Field;
import org.springframework.test.context.cache.ContextCache;
import org.springframework.test.context.cache.DefaultCacheAwareContextLoaderDelegate;

/** Reads the JVM-wide context cache Spring's test framework uses (a package-private static field). */
final class CacheStats {

    static ContextCache cache() {
        try {
            Field f = DefaultCacheAwareContextLoaderDelegate.class.getDeclaredField("defaultContextCache");
            f.setAccessible(true);
            return (ContextCache) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
