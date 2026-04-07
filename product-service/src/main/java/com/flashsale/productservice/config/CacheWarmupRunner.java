package com.flashsale.productservice.config;

import com.flashsale.productservice.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CacheWarmupRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CacheWarmupRunner.class);

    private final CacheProperties cacheProperties;
    private final ProductService productService;

    public CacheWarmupRunner(CacheProperties cacheProperties, ProductService productService) {
        this.cacheProperties = cacheProperties;
        this.productService = productService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!cacheProperties.isWarmupEnabled() || cacheProperties.getWarmupLimit() <= 0) {
            log.info("Product cache warmup skipped. enabled={}, limit={}",
                    cacheProperties.isWarmupEnabled(),
                    cacheProperties.getWarmupLimit());
            return;
        }

        productService.warmupProductCache();
    }
}
