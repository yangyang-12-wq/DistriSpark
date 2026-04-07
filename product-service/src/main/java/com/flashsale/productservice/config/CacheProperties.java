package com.flashsale.productservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.cache")
public class CacheProperties {

    private long productTtlSeconds = 300;
    private long nullTtlSeconds = 60;
    private long ttlJitterSeconds = 120;
    private long lockTtlSeconds = 10;
    private boolean warmupEnabled = true;
    private int warmupLimit = 10;

    public long getProductTtlSeconds() {
        return productTtlSeconds;
    }

    public void setProductTtlSeconds(long productTtlSeconds) {
        this.productTtlSeconds = productTtlSeconds;
    }

    public long getNullTtlSeconds() {
        return nullTtlSeconds;
    }

    public void setNullTtlSeconds(long nullTtlSeconds) {
        this.nullTtlSeconds = nullTtlSeconds;
    }

    public long getTtlJitterSeconds() {
        return ttlJitterSeconds;
    }

    public void setTtlJitterSeconds(long ttlJitterSeconds) {
        this.ttlJitterSeconds = ttlJitterSeconds;
    }

    public long getLockTtlSeconds() {
        return lockTtlSeconds;
    }

    public void setLockTtlSeconds(long lockTtlSeconds) {
        this.lockTtlSeconds = lockTtlSeconds;
    }

    public boolean isWarmupEnabled() {
        return warmupEnabled;
    }

    public void setWarmupEnabled(boolean warmupEnabled) {
        this.warmupEnabled = warmupEnabled;
    }

    public int getWarmupLimit() {
        return warmupLimit;
    }

    public void setWarmupLimit(int warmupLimit) {
        this.warmupLimit = warmupLimit;
    }
}
