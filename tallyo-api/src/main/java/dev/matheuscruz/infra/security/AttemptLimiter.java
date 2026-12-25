package dev.matheuscruz.infra.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Counts attempts per key in a fixed window that starts at the first one. The counters live in memory, so each API
 * instance counts on its own.
 */
@ApplicationScoped
public class AttemptLimiter {

    private static final int MAX_TRACKED_KEYS = 100_000;

    final Duration window;
    final Cache<String, AtomicInteger> attempts;

    public AttemptLimiter(@ConfigProperty(name = "tallyo.rate-limit.window") Duration window) {
        this.window = window;
        this.attempts = Caffeine.newBuilder().expireAfterWrite(window).maximumSize(MAX_TRACKED_KEYS).build();
    }

    public boolean tryAcquire(String key, int limit) {
        return attempts.get(key, ignored -> new AtomicInteger()).incrementAndGet() <= limit;
    }

    public void release(String key) {
        AtomicInteger counter = attempts.getIfPresent(key);
        if (counter != null) {
            counter.decrementAndGet();
        }
    }

    public void reset(String key) {
        attempts.invalidate(key);
    }

    public void resetAll() {
        attempts.invalidateAll();
    }

    public Duration window() {
        return window;
    }
}
