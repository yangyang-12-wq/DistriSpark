package com.flashsale.productservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.flashsale.productservice.config.CacheProperties;
import com.flashsale.productservice.domain.Product;
import com.flashsale.productservice.dto.request.UpdateProductRequest;
import com.flashsale.productservice.dto.response.ProductDetailResponse;
import com.flashsale.productservice.exception.BusinessException;
import com.flashsale.productservice.mapper.ProductMapper;
import com.flashsale.productservice.service.impl.ProductServiceImpl;
import com.flashsale.productservice.support.InstanceTrafficRecorder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductMapper productMapper;

    @Test
    void shouldHitRedisOnSecondRead() {
        Map<String, String> store = new ConcurrentHashMap<>();
        ProductServiceImpl service = createServiceWithInMemoryRedis(store, null);
        Product product = buildProduct(1L, "cache-demo-product");
        when(productMapper.findById(1L)).thenReturn(product);

        ProductDetailResponse firstRead = service.getProductDetail(1L);
        ProductDetailResponse secondRead = service.getProductDetail(1L);

        assertFalse(firstRead.isFromCache());
        assertTrue(secondRead.isFromCache());
        verify(productMapper, times(1)).findById(1L);
    }

    @Test
    void shouldCacheNullValueForMissingProduct() {
        Map<String, String> store = new ConcurrentHashMap<>();
        ProductServiceImpl service = createServiceWithInMemoryRedis(store, null);
        when(productMapper.findById(99L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> service.getProductDetail(99L));
        assertThrows(BusinessException.class, () -> service.getProductDetail(99L));

        assertEquals("__PRODUCT_NOT_FOUND__", store.get("product:detail:99"));
        verify(productMapper, times(1)).findById(99L);
    }

    @Test
    void shouldDeleteCacheAfterUpdate() {
        Map<String, String> store = new ConcurrentHashMap<>();
        ProductServiceImpl service = createServiceWithInMemoryRedis(store, null);
        Product beforeUpdate = buildProduct(1L, "before-update");
        Product afterUpdate = buildProduct(1L, "after-update");
        when(productMapper.findById(1L)).thenReturn(beforeUpdate, afterUpdate, afterUpdate);
        when(productMapper.updateById(any(Product.class))).thenReturn(1);

        ProductDetailResponse firstRead = service.getProductDetail(1L);
        assertFalse(firstRead.isFromCache());
        assertTrue(store.containsKey("product:detail:1"));

        UpdateProductRequest request = new UpdateProductRequest();
        request.setProductName("after-update");
        request.setDescription("updated");
        request.setPrice(new BigDecimal("88.00"));
        request.setSeckillPrice(new BigDecimal("66.00"));
        request.setStatus(1);

        service.updateProduct(1L, request);

        assertFalse(store.containsKey("product:detail:1"));

        ProductDetailResponse afterUpdateRead = service.getProductDetail(1L);
        assertFalse(afterUpdateRead.isFromCache());
        assertEquals("after-update", afterUpdateRead.getProductName());
        verify(productMapper, times(3)).findById(1L);
    }

    @Test
    void shouldAvoidDatabaseQueryWhenAnotherRequestRebuildsCache() throws Exception {
        Product product = buildProduct(1L, "rebuilt-by-another-request");
        String cachedJson = buildObjectMapper().writeValueAsString(product);
        AtomicInteger getCount = new AtomicInteger();

        StringRedisTemplate redisTemplate = createRedisTemplate(
                key -> getCount.incrementAndGet() <= 2 ? null : cachedJson,
                (key, value, ttl) -> {
                },
                (key, value, ttl) -> false,
                key -> false
        );

        ProductServiceImpl service = new ProductServiceImpl(
                productMapper,
                redisTemplate,
                buildObjectMapper(),
                buildCacheProperties(),
                new InstanceTrafficRecorder(),
                "product-service-unit"
        );

        ProductDetailResponse response = service.getProductDetail(1L);

        assertTrue(response.isFromCache());
        assertEquals("rebuilt-by-another-request", response.getProductName());
        verify(productMapper, never()).findById(1L);
    }

    @Test
    void shouldAddRandomTtlWhenCachingProduct() {
        AtomicReference<Duration> durationRef = new AtomicReference<>();
        Map<String, String> store = new ConcurrentHashMap<>();
        ProductServiceImpl service = createServiceWithInMemoryRedis(store, durationRef);
        when(productMapper.findById(1L)).thenReturn(buildProduct(1L, "ttl-demo-product"));

        service.getProductDetail(1L);

        long ttlSeconds = durationRef.get().getSeconds();
        assertTrue(ttlSeconds >= 300);
        assertTrue(ttlSeconds <= 420);
    }

    @Test
    void shouldWarmupOnlyConfiguredNumberOfProducts() {
        Map<String, String> store = new ConcurrentHashMap<>();
        ProductServiceImpl service = createServiceWithInMemoryRedis(store, null);
        when(productMapper.findAllActiveProducts()).thenReturn(List.of(
                buildProduct(1L, "warmup-1"),
                buildProduct(2L, "warmup-2"),
                buildProduct(3L, "warmup-3")
        ));

        service.warmupProductCache();

        assertTrue(store.containsKey("product:detail:1"));
        assertTrue(store.containsKey("product:detail:2"));
        assertFalse(store.containsKey("product:detail:3"));
    }

    private ProductServiceImpl createServiceWithInMemoryRedis(
            Map<String, String> store,
            AtomicReference<Duration> durationRef) {
        StringRedisTemplate redisTemplate = createRedisTemplate(
                store::get,
                (key, value, ttl) -> {
                    if (durationRef != null && key.startsWith("product:detail:")) {
                        durationRef.set(ttl);
                    }
                    store.put(key, value);
                },
                (key, value, ttl) -> store.putIfAbsent(key, value) == null,
                key -> store.remove(key) != null
        );

        return new ProductServiceImpl(
                productMapper,
                redisTemplate,
                buildObjectMapper(),
                buildCacheProperties(),
                new InstanceTrafficRecorder(),
                "product-service-unit"
        );
    }

    @SuppressWarnings("unchecked")
    private StringRedisTemplate createRedisTemplate(
            Function<String, String> getHandler,
            SetHandler setHandler,
            SetIfAbsentHandler setIfAbsentHandler,
            Function<String, Boolean> deleteHandler) {
        ValueOperations<String, String> valueOperations = (ValueOperations<String, String>) Proxy.newProxyInstance(
                ValueOperations.class.getClassLoader(),
                new Class[]{ValueOperations.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "get" -> getHandler.apply((String) args[0]);
                    case "set" -> {
                        setHandler.accept((String) args[0], (String) args[1], (Duration) args[2]);
                        yield null;
                    }
                    case "setIfAbsent" -> setIfAbsentHandler.apply((String) args[0], (String) args[1], (Duration) args[2]);
                    default -> throw new UnsupportedOperationException("Unsupported Redis operation: " + method.getName());
                }
        );

        return new StringRedisTemplate() {
            @Override
            public ValueOperations<String, String> opsForValue() {
                return valueOperations;
            }

            @Override
            public Boolean delete(String key) {
                return deleteHandler.apply(key);
            }
        };
    }

    private CacheProperties buildCacheProperties() {
        CacheProperties cacheProperties = new CacheProperties();
        cacheProperties.setProductTtlSeconds(300);
        cacheProperties.setNullTtlSeconds(60);
        cacheProperties.setTtlJitterSeconds(120);
        cacheProperties.setLockTtlSeconds(10);
        cacheProperties.setWarmupLimit(2);
        cacheProperties.setWarmupEnabled(true);
        return cacheProperties;
    }

    private ObjectMapper buildObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    private Product buildProduct(Long productId, String productName) {
        Product product = new Product();
        product.setProductId(productId);
        product.setProductName(productName);
        product.setDescription("test-description");
        product.setPrice(new BigDecimal("99.00"));
        product.setSeckillPrice(new BigDecimal("79.00"));
        product.setStatus(1);
        product.setActivityId(10001L);
        product.setSeckillStartTime(LocalDateTime.of(2026, 4, 10, 20, 0));
        product.setSeckillEndTime(LocalDateTime.of(2026, 4, 10, 21, 0));
        return product;
    }

    @FunctionalInterface
    private interface SetHandler {
        void accept(String key, String value, Duration ttl);
    }

    @FunctionalInterface
    private interface SetIfAbsentHandler {
        boolean apply(String key, String value, Duration ttl);
    }
}
