package com.flashsale.productservice.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsale.productservice.config.CacheProperties;
import com.flashsale.productservice.datasource.ReadOnlyRoute;
import com.flashsale.productservice.datasource.WriteRoute;
import com.flashsale.productservice.domain.Product;
import com.flashsale.productservice.dto.request.UpdateProductRequest;
import com.flashsale.productservice.dto.response.CacheOperationResponse;
import com.flashsale.productservice.dto.response.CachedProductResult;
import com.flashsale.productservice.dto.response.InstanceStatsResponse;
import com.flashsale.productservice.dto.response.ProductDetailResponse;
import com.flashsale.productservice.dto.response.ProductSummaryResponse;
import com.flashsale.productservice.exception.BusinessException;
import com.flashsale.productservice.exception.ErrorCode;
import com.flashsale.productservice.mapper.ProductMapper;
import com.flashsale.productservice.service.ProductService;
import com.flashsale.productservice.support.InstanceTrafficRecorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private static final String PRODUCT_CACHE_PREFIX = "product:detail:";
    private static final String PRODUCT_CACHE_LOCK_PREFIX = "product:detail:lock:";
    private static final String NULL_CACHE_PLACEHOLDER = "__PRODUCT_NOT_FOUND__";

    private final ProductMapper productMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final CacheProperties cacheProperties;
    private final InstanceTrafficRecorder trafficRecorder;
    private final String instanceId;

    public ProductServiceImpl(
            ProductMapper productMapper,
            StringRedisTemplate stringRedisTemplate,
            ObjectMapper objectMapper,
            CacheProperties cacheProperties,
            InstanceTrafficRecorder trafficRecorder,
            @Value("${app.instance-id}") String instanceId) {
        this.productMapper = productMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        this.cacheProperties = cacheProperties;
        this.trafficRecorder = trafficRecorder;
        this.instanceId = instanceId;
    }

    @Override
    @ReadOnlyRoute
    public List<ProductSummaryResponse> listProducts() {
        trafficRecorder.incrementListRequestCount();
        return productMapper.findAllActiveProducts().stream()
                .map(product -> ProductSummaryResponse.from(product, instanceId))
                .collect(Collectors.toList());
    }

    @Override
    @ReadOnlyRoute
    public ProductDetailResponse getProductDetail(Long productId) {
        trafficRecorder.incrementDetailRequestCount();
        CachedProductResult cachedProductResult = getProductWithCache(productId);
        return ProductDetailResponse.from(cachedProductResult.getProduct(), instanceId, cachedProductResult.isFromCache());
    }

    @Override
    @WriteRoute
    @Transactional
    public ProductDetailResponse updateProduct(Long productId, UpdateProductRequest request) {
        Product product = buildProductForUpdate(productId, request);
        int updatedRows = productMapper.updateById(product);
        if (updatedRows == 0) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        // Cache Aside write path: update DB first, then delete the stale cache entry.
        evictProductCache(productId);

        Product latestProduct = productMapper.findById(productId);
        if (latestProduct == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        return ProductDetailResponse.from(latestProduct, instanceId, false);
    }

    @Override
    public CacheOperationResponse clearProductCache(Long productId) {
        return new CacheOperationResponse(productId, evictProductCache(productId), instanceId);
    }

    @Override
    @ReadOnlyRoute
    public InstanceStatsResponse getInstanceStats() {
        return new InstanceStatsResponse(
                instanceId,
                trafficRecorder.getProductDetailRequestCount(),
                trafficRecorder.getProductListRequestCount()
        );
    }

    @Override
    @ReadOnlyRoute
    public void warmupProductCache() {
        List<Product> hotProducts = productMapper.findAllActiveProducts().stream()
                .limit(cacheProperties.getWarmupLimit())
                .collect(Collectors.toList());

        int warmedCount = 0;
        for (Product product : hotProducts) {
            try {
                cacheProduct(buildProductCacheKey(product.getProductId()), product);
                warmedCount++;
            } catch (DataAccessException ex) {
                log.warn("Product cache warmup stopped because Redis is unavailable.", ex);
                return;
            }
        }
        log.info("Product cache warmup finished. warmedCount={}", warmedCount);
    }

    private CachedProductResult getProductWithCache(Long productId) {
        try {
            return getProductWithRedis(productId);
        } catch (DataAccessException ex) {
            log.warn("Redis unavailable, fallback to database. productId={}", productId, ex);
            return new CachedProductResult(loadProductFromDb(productId), false);
        }
    }

    private CachedProductResult getProductWithRedis(Long productId) {
        String cacheKey = buildProductCacheKey(productId);
        String cachedValue = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cachedValue != null) {
            return buildProductResultFromCacheValue(productId, cachedValue, true);
        }

        String lockKey = buildProductLockKey(productId);
        boolean lockAcquired = tryAcquireLock(lockKey);
        if (lockAcquired) {
            try {
                String doubleCheck = stringRedisTemplate.opsForValue().get(cacheKey);
                if (doubleCheck != null) {
                    return buildProductResultFromCacheValue(productId, doubleCheck, true);
                }

                Product product = productMapper.findById(productId);
                if (product == null) {
                    cacheNullValue(cacheKey);
                    throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
                }

                cacheProduct(cacheKey, product);
                return new CachedProductResult(product, false);
            } finally {
                releaseLock(lockKey);
            }
        }

        for (int retry = 0; retry < 5; retry++) {
            sleepQuietly(50L);
            cachedValue = stringRedisTemplate.opsForValue().get(cacheKey);
            if (cachedValue != null) {
                return buildProductResultFromCacheValue(productId, cachedValue, true);
            }
        }

        return new CachedProductResult(loadProductFromDb(productId), false);
    }

    private Product buildProductForUpdate(Long productId, UpdateProductRequest request) {
        Product product = new Product();
        product.setProductId(productId);
        product.setProductName(request.getProductName().trim());
        product.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setSeckillPrice(request.getSeckillPrice());
        product.setStatus(request.getStatus());
        product.setActivityId(request.getActivityId());
        product.setSeckillStartTime(request.getSeckillStartTime());
        product.setSeckillEndTime(request.getSeckillEndTime());
        return product;
    }

    private CachedProductResult buildProductResultFromCacheValue(Long productId, String cachedValue, boolean fromCache) {
        if (NULL_CACHE_PLACEHOLDER.equals(cachedValue)) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        try {
            Product product = objectMapper.readValue(cachedValue, Product.class);
            return new CachedProductResult(product, fromCache);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to parse cached product, fallback to database. productId={}", productId, ex);
            return new CachedProductResult(loadProductFromDb(productId), false);
        }
    }

    private Product loadProductFromDb(Long productId) {
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        return product;
    }

    private void cacheProduct(String cacheKey, Product product) {
        try {
            String json = objectMapper.writeValueAsString(product);
            stringRedisTemplate.opsForValue().set(cacheKey, json, buildProductCacheTtl());
        } catch (JsonProcessingException ex) {
            log.warn("Failed to write product to redis cache. key={}", cacheKey, ex);
        }
    }

    private void cacheNullValue(String cacheKey) {
        stringRedisTemplate.opsForValue().set(cacheKey, NULL_CACHE_PLACEHOLDER, buildNullCacheTtl());
    }

    private boolean evictProductCache(Long productId) {
        try {
            String cacheKey = buildProductCacheKey(productId);
            Boolean deleted = stringRedisTemplate.delete(cacheKey);
            return Boolean.TRUE.equals(deleted);
        } catch (DataAccessException ex) {
            log.warn("Redis unavailable, cache eviction skipped. productId={}", productId, ex);
            return false;
        }
    }

    private boolean tryAcquireLock(String lockKey) {
        Boolean acquired = stringRedisTemplate.opsForValue().setIfAbsent(
                lockKey,
                instanceId,
                Duration.ofSeconds(cacheProperties.getLockTtlSeconds())
        );
        return Boolean.TRUE.equals(acquired);
    }

    private void releaseLock(String lockKey) {
        String currentLockValue = stringRedisTemplate.opsForValue().get(lockKey);
        if (instanceId.equals(currentLockValue)) {
            stringRedisTemplate.delete(lockKey);
        }
    }

    private Duration buildProductCacheTtl() {
        long jitter = ThreadLocalRandom.current().nextLong(cacheProperties.getTtlJitterSeconds() + 1);
        return Duration.ofSeconds(cacheProperties.getProductTtlSeconds() + jitter);
    }

    private Duration buildNullCacheTtl() {
        long jitterRange = Math.max(2, cacheProperties.getTtlJitterSeconds() / 4);
        long jitter = ThreadLocalRandom.current().nextLong(jitterRange);
        return Duration.ofSeconds(cacheProperties.getNullTtlSeconds() + jitter);
    }

    private String buildProductCacheKey(Long productId) {
        return PRODUCT_CACHE_PREFIX + productId;
    }

    private String buildProductLockKey(Long productId) {
        return PRODUCT_CACHE_LOCK_PREFIX + productId;
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
