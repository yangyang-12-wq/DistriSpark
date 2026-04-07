package com.flashsale.inventoryservice.service.impl;

import com.flashsale.common.inventory.ReleaseStockRequest;
import com.flashsale.common.inventory.ReserveStockRequest;
import com.flashsale.common.inventory.ReserveStockResponse;
import com.flashsale.common.mq.StockConfirmCommand;
import com.flashsale.common.mq.StockResultEvent;
import com.flashsale.inventoryservice.config.InventoryProperties;
import com.flashsale.inventoryservice.domain.Inventory;
import com.flashsale.inventoryservice.domain.StockReservation;
import com.flashsale.inventoryservice.dto.response.InventoryResponse;
import com.flashsale.inventoryservice.dto.response.StockReservationResponse;
import com.flashsale.inventoryservice.exception.BusinessException;
import com.flashsale.inventoryservice.exception.ErrorCode;
import com.flashsale.inventoryservice.mapper.InventoryMapper;
import com.flashsale.inventoryservice.mapper.StockReservationMapper;
import com.flashsale.inventoryservice.mq.StockResultProducer;
import com.flashsale.inventoryservice.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class InventoryServiceImpl implements InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryServiceImpl.class);
    private static final String STATUS_RESERVED = "RESERVED";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_RELEASED = "RELEASED";
    private static final String EVENT_NONE = "NONE";
    private static final String EVENT_PENDING = "PENDING";

    private final InventoryMapper inventoryMapper;
    private final StockReservationMapper stockReservationMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final DefaultRedisScript<Long> seckillReserveScript;
    private final DefaultRedisScript<Long> seckillReleaseScript;
    private final StockResultProducer stockResultProducer;
    private final InventoryProperties properties;

    public InventoryServiceImpl(
            InventoryMapper inventoryMapper,
            StockReservationMapper stockReservationMapper,
            StringRedisTemplate stringRedisTemplate,
            DefaultRedisScript<Long> seckillReserveScript,
            DefaultRedisScript<Long> seckillReleaseScript,
            StockResultProducer stockResultProducer,
            InventoryProperties properties) {
        this.inventoryMapper = inventoryMapper;
        this.stockReservationMapper = stockReservationMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.seckillReserveScript = seckillReserveScript;
        this.seckillReleaseScript = seckillReleaseScript;
        this.stockResultProducer = stockResultProducer;
        this.properties = properties;
    }

    @Override
    public InventoryResponse getInventory(Long productId) {
        Inventory inventory = inventoryMapper.findByProductId(productId);
        if (inventory == null) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_FOUND);
        }
        return InventoryResponse.from(inventory);
    }

    @Override
    public StockReservationResponse getReservation(Long orderId) {
        StockReservation reservation = stockReservationMapper.findByOrderId(orderId);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.RESERVATION_NOT_FOUND);
        }
        return StockReservationResponse.from(reservation);
    }

    @Override
    @Transactional
    public ReserveStockResponse reserveStock(ReserveStockRequest request) {
        validateReserveRequest(request);

        StockReservation existingReservation = stockReservationMapper.findByOrderId(request.getOrderId());
        if (existingReservation != null) {
            if (STATUS_RESERVED.equals(existingReservation.getReservationStatus())
                    || STATUS_CONFIRMED.equals(existingReservation.getReservationStatus())) {
                return ReserveStockResponse.success(request.getOrderId(), request.getProductId(), request.getQuantity(), true);
            }
            return ReserveStockResponse.failure("RESERVATION_RELEASED", "stock reservation already released");
        }

        Inventory inventory = inventoryMapper.findByProductId(request.getProductId());
        if (inventory == null) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_FOUND);
        }

        warmupStockIfNecessary(request, inventory.getAvailableStock());
        long reserveResult = executeReserveScript(request);
        if (reserveResult == 3L) {
            warmupStock(request, inventory.getAvailableStock());
            reserveResult = executeReserveScript(request);
        }
        if (reserveResult != 0L) {
            return mapReserveFailure(reserveResult);
        }

        try {
            stockReservationMapper.insert(buildReservation(request));
        } catch (DuplicateKeyException ex) {
            StockReservation duplicated = stockReservationMapper.findByOrderId(request.getOrderId());
            if (duplicated != null && (STATUS_RESERVED.equals(duplicated.getReservationStatus())
                    || STATUS_CONFIRMED.equals(duplicated.getReservationStatus()))) {
                return ReserveStockResponse.success(request.getOrderId(), request.getProductId(), request.getQuantity(), true);
            }
            executeReleaseScript(request.getActivityId(), request.getProductId(), request.getUserId(), request.getQuantity());
            return ReserveStockResponse.failure("RESERVE_DUPLICATED", "duplicate stock reservation");
        }

        return ReserveStockResponse.success(request.getOrderId(), request.getProductId(), request.getQuantity(), false);
    }

    @Override
    @Transactional
    public void releaseStock(ReleaseStockRequest request) {
        if (request == null || request.getOrderId() == null) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }

        StockReservation reservation = stockReservationMapper.findByOrderId(request.getOrderId());
        if (reservation == null) {
            return;
        }
        if (STATUS_RELEASED.equals(reservation.getReservationStatus())
                || STATUS_CONFIRMED.equals(reservation.getReservationStatus())) {
            return;
        }

        executeReleaseScript(reservation.getActivityId(), reservation.getProductId(), reservation.getUserId(), reservation.getQuantity());
        stockReservationMapper.updateStatus(reservation.getOrderId(), STATUS_RELEASED, EVENT_NONE, request.getReason());
    }

    @Override
    @Transactional
    public void processStockConfirmCommand(StockConfirmCommand command) {
        StockReservation reservation = stockReservationMapper.findByOrderId(command.getOrderId());
        if (reservation == null) {
            throw new BusinessException(ErrorCode.RESERVATION_NOT_FOUND);
        }
        if (STATUS_CONFIRMED.equals(reservation.getReservationStatus())
                || STATUS_RELEASED.equals(reservation.getReservationStatus())) {
            dispatchAfterCommit(buildStockResultEvent(reservation));
            return;
        }

        int updatedRows = inventoryMapper.deductAvailableStock(command.getProductId(), command.getQuantity());
        if (updatedRows == 0) {
            executeReleaseScript(command.getActivityId(), command.getProductId(), command.getUserId(), command.getQuantity());
            stockReservationMapper.updateStatus(command.getOrderId(), STATUS_RELEASED, EVENT_PENDING, "database stock not enough");
        } else {
            stockReservationMapper.updateStatus(command.getOrderId(), STATUS_CONFIRMED, EVENT_PENDING, null);
        }

        dispatchAfterCommit(buildStockResultEvent(stockReservationMapper.findByOrderId(command.getOrderId())));
    }

    @Override
    @Transactional
    public void handleStockConfirmDeadLetter(StockConfirmCommand command) {
        StockReservation reservation = stockReservationMapper.findByOrderId(command.getOrderId());
        if (reservation == null) {
            return;
        }
        if (STATUS_CONFIRMED.equals(reservation.getReservationStatus())
                || STATUS_RELEASED.equals(reservation.getReservationStatus())) {
            dispatchAfterCommit(buildStockResultEvent(reservation));
            return;
        }

        executeReleaseScript(command.getActivityId(), command.getProductId(), command.getUserId(), command.getQuantity());
        stockReservationMapper.updateStatus(
                command.getOrderId(),
                STATUS_RELEASED,
                EVENT_PENDING,
                "stock confirm message moved to dead letter"
        );
        dispatchAfterCommit(buildStockResultEvent(stockReservationMapper.findByOrderId(command.getOrderId())));
    }

    @Override
    @Scheduled(fixedDelayString = "${app.inventory.result-retry-delay-ms}")
    public void retryPendingResultEvents() {
        List<StockReservation> reservations = stockReservationMapper.findPendingResultEvents(properties.getResultRetryBatchSize());
        for (StockReservation reservation : reservations) {
            dispatchStockResult(buildStockResultEvent(reservation));
        }
    }

    private void validateReserveRequest(ReserveStockRequest request) {
        if (request == null
                || request.getOrderId() == null
                || request.getUserId() == null
                || request.getProductId() == null
                || request.getActivityId() == null
                || request.getQuantity() == null
                || request.getQuantity() <= 0) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }
    }

    private StockReservation buildReservation(ReserveStockRequest request) {
        StockReservation reservation = new StockReservation();
        reservation.setOrderId(request.getOrderId());
        reservation.setUserId(request.getUserId());
        reservation.setProductId(request.getProductId());
        reservation.setActivityId(request.getActivityId());
        reservation.setQuantity(request.getQuantity());
        reservation.setReservationStatus(STATUS_RESERVED);
        reservation.setEventStatus(EVENT_NONE);
        return reservation;
    }

    private void warmupStockIfNecessary(ReserveStockRequest request, Integer availableStock) {
        String stockKey = buildStockKey(request.getActivityId(), request.getProductId());
        if (stringRedisTemplate.opsForValue().get(stockKey) == null) {
            warmupStock(request, availableStock);
        }
    }

    private void warmupStock(ReserveStockRequest request, Integer availableStock) {
        stringRedisTemplate.opsForValue().set(
                buildStockKey(request.getActivityId(), request.getProductId()),
                String.valueOf(Math.max(availableStock, 0)),
                Duration.ofHours(properties.getStockCacheTtlHours())
        );
    }

    private long executeReserveScript(ReserveStockRequest request) {
        Long result = stringRedisTemplate.execute(
                seckillReserveScript,
                List.of(
                        buildStockKey(request.getActivityId(), request.getProductId()),
                        buildLimitKey(request.getActivityId(), request.getProductId())
                ),
                request.getUserId().toString(),
                request.getQuantity().toString(),
                request.getPurchaseLimit() == null
                        ? String.valueOf(properties.getPurchaseLimit())
                        : request.getPurchaseLimit().toString()
        );
        return result == null ? -1L : result;
    }

    private void executeReleaseScript(Long activityId, Long productId, Long userId, Integer quantity) {
        stringRedisTemplate.execute(
                seckillReleaseScript,
                List.of(buildStockKey(activityId, productId), buildLimitKey(activityId, productId)),
                quantity.toString(),
                userId.toString()
        );
    }

    private ReserveStockResponse mapReserveFailure(long reserveResult) {
        if (reserveResult == 1L) {
            return ReserveStockResponse.failure("SOLD_OUT", "stock is not enough");
        }
        if (reserveResult == 2L) {
            return ReserveStockResponse.failure("LIMIT_EXCEEDED", "purchase limit exceeded");
        }
        return ReserveStockResponse.failure("RESERVE_FAILED", "stock reserve failed");
    }

    private StockResultEvent buildStockResultEvent(StockReservation reservation) {
        StockResultEvent event = new StockResultEvent();
        event.setOrderId(reservation.getOrderId());
        event.setUserId(reservation.getUserId());
        event.setProductId(reservation.getProductId());
        event.setActivityId(reservation.getActivityId());
        event.setQuantity(reservation.getQuantity());
        event.setSuccess(STATUS_CONFIRMED.equals(reservation.getReservationStatus()));
        event.setReservationStatus(reservation.getReservationStatus());
        event.setReason(reservation.getFailureReason());
        return event;
    }

    private void dispatchAfterCommit(StockResultEvent event) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            dispatchStockResult(event);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                dispatchStockResult(event);
            }
        });
    }

    private void dispatchStockResult(StockResultEvent event) {
        CompletableFuture<Void> future = stockResultProducer.send(event);
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.warn("Failed to send stock result event. orderId={}", event.getOrderId(), ex);
                return;
            }
            stockReservationMapper.markEventSent(event.getOrderId());
        });
    }

    private String buildStockKey(Long activityId, Long productId) {
        return properties.getStockKeyPrefix() + activityId + ":" + productId;
    }

    private String buildLimitKey(Long activityId, Long productId) {
        return properties.getUserLimitKeyPrefix() + activityId + ":" + productId;
    }
}
