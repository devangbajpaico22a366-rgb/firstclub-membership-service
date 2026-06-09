package com.firstclub.membership.concurrency;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Per-key mutual exclusion using a fixed-size stripe pool.
 *
 * A naive ConcurrentHashMap<K, Lock> grows without bound (one entry per user,
 * forever). This implementation hashes each key into one of STRIPES locks, so
 * memory is O(STRIPES) regardless of how many distinct keys are seen.
 *
 * Trade-off: different keys can share a stripe (contend), but at 64 stripes
 * the probability of collision is ~1.6% for any two users.
 */
public final class KeyedLockManager<K> {

    private static final int STRIPES = 64;
    private final ReentrantLock[] locks;

    public KeyedLockManager() {
        locks = new ReentrantLock[STRIPES];
        for (int i = 0; i < STRIPES; i++) {
            locks[i] = new ReentrantLock();
        }
    }

    public <T> T withLock(K key, Supplier<T> action) {
        ReentrantLock lock = stripeFor(key);
        lock.lock();
        try {
            return action.get();
        } finally {
            lock.unlock();
        }
    }

    private ReentrantLock stripeFor(K key) {
        // Math.abs can return MIN_VALUE for Integer.MIN_VALUE; mask with 0x7FFFFFFF first
        int stripe = (key.hashCode() & 0x7FFFFFFF) % STRIPES;
        return locks[stripe];
    }
}
