package com.flashsale.productservice.support;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class InstanceTrafficRecorder {

    private final AtomicLong productDetailRequestCount = new AtomicLong();
    private final AtomicLong productListRequestCount = new AtomicLong();

    public long incrementDetailRequestCount() {
        return productDetailRequestCount.incrementAndGet();
    }

    public long incrementListRequestCount() {
        return productListRequestCount.incrementAndGet();
    }

    public long getProductDetailRequestCount() {
        return productDetailRequestCount.get();
    }

    public long getProductListRequestCount() {
        return productListRequestCount.get();
    }
}
