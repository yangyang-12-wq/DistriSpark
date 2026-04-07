package com.flashsale.inventoryservice;

import com.flashsale.common.inventory.ReleaseStockRequest;
import com.flashsale.common.inventory.ReserveStockRequest;
import com.flashsale.common.inventory.ReserveStockResponse;
import com.flashsale.common.mq.StockConfirmCommand;
import com.flashsale.inventoryservice.config.InventoryProperties;
import com.flashsale.inventoryservice.domain.Inventory;
import com.flashsale.inventoryservice.domain.StockReservation;
import com.flashsale.inventoryservice.mapper.InventoryMapper;
import com.flashsale.inventoryservice.mapper.StockReservationMapper;
import com.flashsale.inventoryservice.mq.StockResultProducer;
import com.flashsale.inventoryservice.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;

import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private StockReservationMapper stockReservationMapper;

    @Mock
    private StockResultProducer stockResultProducer;

    private DefaultRedisScript<Long> reserveScript;
    private DefaultRedisScript<Long> releaseScript;
    private InventoryServiceImpl inventoryService;

    @BeforeEach
    void setUp() {
        InventoryProperties properties = new InventoryProperties();
        properties.setStockKeyPrefix("seckill:stock:");
        properties.setUserLimitKeyPrefix("seckill:limit:");
        properties.setPurchaseLimit(1);
        properties.setStockCacheTtlHours(24);
        properties.setResultRetryBatchSize(10);

        reserveScript = new DefaultRedisScript<>();
        releaseScript = new DefaultRedisScript<>();

        inventoryService = new InventoryServiceImpl(
                inventoryMapper,
                stockReservationMapper,
                createInMemoryRedisTemplate(),
                reserveScript,
                releaseScript,
                stockResultProducer,
                properties
        );
    }

    @Test
    void reserveStockShouldWarmupAndReserveSuccessfully() {
        ReserveStockRequest request = buildReserveRequest();
        when(stockReservationMapper.findByOrderId(1001L)).thenReturn(null);
        when(inventoryMapper.findByProductId(1L)).thenReturn(buildInventory(10));

        ReserveStockResponse response = inventoryService.reserveStock(request);

        assertTrue(response.isSuccess());
        assertFalse(response.isIdempotent());
        verify(stockReservationMapper).insert(any(StockReservation.class));
    }

    @Test
    void reserveStockShouldRejectWhenPurchaseLimitExceeded() {
        ReserveStockRequest request = buildReserveRequest();
        when(stockReservationMapper.findByOrderId(1001L)).thenReturn(null);
        when(inventoryMapper.findByProductId(1L)).thenReturn(buildInventory(10));
        when(stockReservationMapper.insert(any(StockReservation.class))).thenAnswer(invocation -> null);

        ReserveStockResponse first = inventoryService.reserveStock(request);
        ReserveStockRequest secondRequest = buildReserveRequest();
        secondRequest.setOrderId(1002L);

        ReserveStockResponse second = inventoryService.reserveStock(secondRequest);

        assertTrue(first.isSuccess());
        assertFalse(second.isSuccess());
        assertEquals("LIMIT_EXCEEDED", second.getCode());
    }

    @Test
    void processStockConfirmCommandShouldDeductDatabaseStockAndSendEvent() {
        StockConfirmCommand command = buildConfirmCommand();
        StockReservation reservation = buildReservation("RESERVED", "NONE");
        when(stockReservationMapper.findByOrderId(1001L)).thenReturn(reservation, buildReservation("CONFIRMED", "PENDING"));
        when(inventoryMapper.deductAvailableStock(1L, 1)).thenReturn(1);
        when(stockResultProducer.send(any())).thenReturn(CompletableFuture.completedFuture(null));

        inventoryService.processStockConfirmCommand(command);

        verify(inventoryMapper).deductAvailableStock(1L, 1);
        verify(stockReservationMapper).updateStatus(1001L, "CONFIRMED", "PENDING", null);
        verify(stockResultProducer).send(any());
        verify(stockReservationMapper).markEventSent(1001L);
    }

    @Test
    void handleStockConfirmDeadLetterShouldReleaseReservation() {
        StockConfirmCommand command = buildConfirmCommand();
        StockReservation reservation = buildReservation("RESERVED", "NONE");
        when(stockReservationMapper.findByOrderId(1001L)).thenReturn(reservation, buildReservation("RELEASED", "PENDING"));
        when(stockResultProducer.send(any())).thenReturn(CompletableFuture.completedFuture(null));

        inventoryService.handleStockConfirmDeadLetter(command);

        verify(stockReservationMapper).updateStatus(1001L, "RELEASED", "PENDING", "stock confirm message moved to dead letter");
        verify(stockResultProducer).send(any());
    }

    @Test
    void releaseStockShouldBeIdempotentWhenReservationAlreadyReleased() {
        ReleaseStockRequest request = new ReleaseStockRequest();
        request.setOrderId(1001L);
        StockReservation reservation = buildReservation("RELEASED", "NONE");
        when(stockReservationMapper.findByOrderId(1001L)).thenReturn(reservation);

        inventoryService.releaseStock(request);

        verify(stockReservationMapper, never()).updateStatus(1001L, "RELEASED", "NONE", null);
    }

    @SuppressWarnings("unchecked")
    private StringRedisTemplate createInMemoryRedisTemplate() {
        Map<String, String> values = new ConcurrentHashMap<>();
        Map<String, Map<String, Integer>> hashes = new ConcurrentHashMap<>();

        ValueOperations<String, String> valueOperations = (ValueOperations<String, String>) Proxy.newProxyInstance(
                ValueOperations.class.getClassLoader(),
                new Class[]{ValueOperations.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "get" -> values.get((String) args[0]);
                    case "set" -> {
                        values.put((String) args[0], (String) args[1]);
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException("Unsupported Redis operation: " + method.getName());
                }
        );

        return new StringRedisTemplate() {
            @Override
            public ValueOperations<String, String> opsForValue() {
                return valueOperations;
            }

            @Override
            public <T> T execute(RedisScript<T> script, List<String> keys, Object... args) {
                if (script == reserveScript) {
                    String stockValue = values.get(keys.get(0));
                    if (stockValue == null) {
                        return (T) Long.valueOf(3L);
                    }
                    int quantity = Integer.parseInt(args[1].toString());
                    int purchaseLimit = Integer.parseInt(args[2].toString());
                    String userId = args[0].toString();
                    Map<String, Integer> userCount = hashes.computeIfAbsent(keys.get(1), key -> new ConcurrentHashMap<>());
                    int purchased = userCount.getOrDefault(userId, 0);
                    if (purchased + quantity > purchaseLimit) {
                        return (T) Long.valueOf(2L);
                    }
                    int currentStock = Integer.parseInt(stockValue);
                    if (currentStock < quantity) {
                        return (T) Long.valueOf(1L);
                    }
                    values.put(keys.get(0), String.valueOf(currentStock - quantity));
                    userCount.put(userId, purchased + quantity);
                    return (T) Long.valueOf(0L);
                }
                if (script == releaseScript) {
                    int quantity = Integer.parseInt(args[0].toString());
                    String userId = args[1].toString();
                    int currentStock = Integer.parseInt(values.getOrDefault(keys.get(0), "0"));
                    values.put(keys.get(0), String.valueOf(currentStock + quantity));
                    Map<String, Integer> userCount = hashes.computeIfAbsent(keys.get(1), key -> new ConcurrentHashMap<>());
                    int purchased = userCount.getOrDefault(userId, 0);
                    if (purchased <= quantity) {
                        userCount.remove(userId);
                    } else {
                        userCount.put(userId, purchased - quantity);
                    }
                    return (T) Long.valueOf(0L);
                }
                return null;
            }
        };
    }

    private ReserveStockRequest buildReserveRequest() {
        ReserveStockRequest request = new ReserveStockRequest();
        request.setOrderId(1001L);
        request.setUserId(1L);
        request.setProductId(1L);
        request.setActivityId(10001L);
        request.setQuantity(1);
        request.setPurchaseLimit(1);
        return request;
    }

    private Inventory buildInventory(int availableStock) {
        Inventory inventory = new Inventory();
        inventory.setProductId(1L);
        inventory.setTotalStock(availableStock);
        inventory.setAvailableStock(availableStock);
        inventory.setLockedStock(0);
        return inventory;
    }

    private StockReservation buildReservation(String status, String eventStatus) {
        StockReservation reservation = new StockReservation();
        reservation.setOrderId(1001L);
        reservation.setUserId(1L);
        reservation.setProductId(1L);
        reservation.setActivityId(10001L);
        reservation.setQuantity(1);
        reservation.setReservationStatus(status);
        reservation.setEventStatus(eventStatus);
        return reservation;
    }

    private StockConfirmCommand buildConfirmCommand() {
        StockConfirmCommand command = new StockConfirmCommand();
        command.setOrderId(1001L);
        command.setOrderNo("FS1001");
        command.setUserId(1L);
        command.setProductId(1L);
        command.setActivityId(10001L);
        command.setQuantity(1);
        return command;
    }
}
