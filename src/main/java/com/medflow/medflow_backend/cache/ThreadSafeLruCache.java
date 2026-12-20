package com.medflow.medflow_backend.cache;

import com.medflow.medflow_backend.exception.BusinessValidationException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

public class ThreadSafeLruCache<K, V> {

    private final int maxCapacity;

    private final ReentrantLock lock = new ReentrantLock();

    private final LinkedHashMap<K, V> cache;

    private final AtomicLong hitCount = new AtomicLong(0);
    private final AtomicLong missCount = new AtomicLong(0);
    public ThreadSafeLruCache(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new BusinessValidationException(
                    "maxCapacity must be greater than 0"
            );
        }

        this.maxCapacity = maxCapacity;

        this.cache = new LinkedHashMap<K, V>(16, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(
                    Map.Entry<K, V> eldest) {

                return size() > ThreadSafeLruCache.this.maxCapacity;
            }
        };
    }

    public Optional<V> get(K key) {
        if(key == null) {
            throw new BusinessValidationException("Key must not be null");
        }
        lock.lock();
        try {
            V value = cache.get(key);
            if (value != null) {
                hitCount.incrementAndGet();
            } else {
                missCount.incrementAndGet();
            }
            return Optional.ofNullable(value);
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) {
        // Implementation
        if(key == null || value == null) {
            throw new BusinessValidationException("Key and value must not be null");
        }
        lock.lock();
        try{
            cache.put(key, value);
        } finally {
            lock.unlock();
        }
    }

    public void evict(K key) {
        // Implementation
        if(key == null) {
            throw new BusinessValidationException("Key must not be null");
        }
        lock.lock();
        try{
            cache.remove(key);
        } finally {
            lock.unlock();
        }
    }

    public void clear() {
        // Implementation
        lock.lock();
        try{
            cache.clear();
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        // Implementation
        lock.lock();
        try{
            return cache.size();
        } finally {
            lock.unlock();
        }
    }

    public long getHitCount() {
        return hitCount.get();
    }

    public long getMissCount() {
        return missCount.get();
    }
}
