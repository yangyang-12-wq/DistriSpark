package com.flashsale.orderservice.service.impl;

import com.flashsale.common.inventory.ReleaseStockRequest;
import com.flashsale.common.inventory.ReserveStockRequest;
import com.flashsale.common.inventory.ReserveStockResponse;
import com.flashsale.common.mq.PaymentResultEvent;
import com.flashsale.common.mq.StockConfirmCommand;
import com.flashsale.common.mq.StockResultEvent;
import com.flashsale.common.payment.PaymentSubmitRequest;
import com.flashsale.common.payment.PaymentSubmitResponse;
import com.flashsale.orderservice.client.InventoryServiceClient;
import com.flashsale.orderservice.client.PaymentServiceClient;
import com.flashsale.orderservice.client.ProductServiceClient;
import com.flashsale.orderservice.client.dto.ProductDetailPayload;
import com.flashsale.orderservice.config.OrderProperties;
import com.flashsale.orderservice.domain.Order;
import com.flashsale.orderservice.dto.request.PayOrderRequest;
import com.flashsale.orderservice.dto.request.SeckillOrderRequest;
import com.flashsale.orderservice.dto.response.OrderQueryResponse;
import com.flashsale.orderservice.dto.response.PayOrderResponse;
import com.flashsale.orderservice.dto.response.SeckillSubmitResponse;
import com.flashsale.orderservice.exception.BusinessException;
import com.flashsale.orderservice.exception.ErrorCode;
import com.flashsale.orderservice.mapper.OrderMapper;
import com.flashsale.orderservice.mq.StockConfirmProducer;
import com.flashsale.orderservice.service.OrderService;
import com.flashsale.orderservice.support.OrderStatus;
import com.flashsale.orderservice.support.SnowflakeIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    private static final int DEFAULT_QUANTITY = 1;

    private final ProductServiceClient productServiceClient;
    private final InventoryServiceClient inventoryServiceClient;
    private final PaymentServiceClient paymentServiceClient;
    private final OrderMapper orderMapper;
    private final StockConfirmProducer stockConfirmProducer;
    private final SnowflakeIdGenerator snowflakeIdGenerator;
    private final OrderProperties orderProperties;

    public OrderServiceImpl(
            ProductServiceClient productServiceClient,
            InventoryServiceClient inventoryServiceClient,
            PaymentServiceClient paymentServiceClient,
            OrderMapper orderMapper,
            StockConfirmProducer stockConfirmProducer,
            SnowflakeIdGenerator snowflakeIdGenerator,
            OrderProperties orderProperties) {
        this.productServiceClient = productServiceClient;
        this.inventoryServiceClient = inventoryServiceClient;
        this.paymentServiceClient = paymentServiceClient;
        this.orderMapper = orderMapper;
        this.stockConfirmProducer = stockConfirmProducer;
        this.snowflakeIdGenerator = snowflakeIdGenerator;
        this.orderProperties = orderProperties;
    }

    @Override
    public SeckillSubmitResponse submitSeckillOrder(SeckillOrderRequest request) {
        ProductDetailPayload product = loadAndValidateProduct(request.getProductId());
        Order order = buildPendingOrder(request.getUserId(), product);

        ReserveStockResponse reserveResponse = inventoryServiceClient.reserveStock(buildReserveRequest(order));
        if (!reserveResponse.isSuccess()) {
            throw mapReserveFailure(reserveResponse);
        }

        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException ex) {
            releaseReservedStock(order.getOrderId(), "duplicate order");
            throw new BusinessException(ErrorCode.DUPLICATE_ORDER);
        } catch (RuntimeException ex) {
            releaseReservedStock(order.getOrderId(), "order insert failed");
            throw ex;
        }

        try {
            stockConfirmProducer.send(buildStockConfirmCommand(order)).join();
        } catch (RuntimeException ex) {
            orderMapper.updateStatusIfCurrentIn(
                    order.getOrderId(),
                    List.of(OrderStatus.PENDING_STOCK.name()),
                    OrderStatus.FAILED.name(),
                    "Stock confirmation message send failed"
            );
            releaseReservedStock(order.getOrderId(), "stock confirmation message send failed");
            throw new BusinessException(ErrorCode.MESSAGE_SEND_FAILED);
        }

        return new SeckillSubmitResponse(
                order.getOrderId(),
                order.getOrderNo(),
                order.getOrderStatus(),
                "Order accepted and awaiting stock confirmation"
        );
    }

    @Override
    public PayOrderResponse payOrder(Long orderId, PayOrderRequest request) {
        Order order = requireOrder(orderId);
        if (!order.getUserId().equals(request.getUserId())) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }

        if (OrderStatus.PAID.name().equals(order.getOrderStatus())) {
            PaymentSubmitResponse response = new PaymentSubmitResponse();
            response.setOrderId(orderId);
            response.setPaymentStatus("SUCCESS");
            response.setMessage("Order already paid");
            response.setIdempotent(true);
            return PayOrderResponse.from(response);
        }

        if (!OrderStatus.CREATED.name().equals(order.getOrderStatus())
                && !OrderStatus.PAY_FAILED.name().equals(order.getOrderStatus())) {
            throw new BusinessException(ErrorCode.ORDER_NOT_PAYABLE);
        }

        PaymentSubmitRequest submitRequest = new PaymentSubmitRequest();
        submitRequest.setOrderId(order.getOrderId());
        submitRequest.setUserId(order.getUserId());
        submitRequest.setPaymentAmount(order.getOrderAmount());
        submitRequest.setSimulateSuccess(Boolean.TRUE.equals(request.getSimulateSuccess()));

        try {
            return PayOrderResponse.from(paymentServiceClient.submitPayment(submitRequest));
        } catch (BusinessException ex) {
            if (ex.getErrorCode() == ErrorCode.REMOTE_SERVICE_ERROR) {
                throw new BusinessException(ErrorCode.PAYMENT_REQUEST_FAILED);
            }
            throw ex;
        }
    }

    @Override
    public OrderQueryResponse getOrderById(Long orderId) {
        return OrderQueryResponse.fromOrder(requireOrder(orderId));
    }

    @Override
    public List<OrderQueryResponse> listOrdersByUserId(Long userId) {
        return orderMapper.findByUserId(userId).stream()
                .map(OrderQueryResponse::fromOrder)
                .toList();
    }

    @Override
    public void handleStockResult(StockResultEvent event) {
        if (event == null || event.getOrderId() == null) {
            return;
        }

        if (event.isSuccess()) {
            orderMapper.updateStatusIfCurrentIn(
                    event.getOrderId(),
                    List.of(OrderStatus.PENDING_STOCK.name()),
                    OrderStatus.CREATED.name(),
                    null
            );
            return;
        }

        orderMapper.updateStatusIfCurrentIn(
                event.getOrderId(),
                List.of(OrderStatus.PENDING_STOCK.name()),
                OrderStatus.FAILED.name(),
                defaultText(event.getReason(), "Stock confirmation failed")
        );
    }

    @Override
    public void handlePaymentResult(PaymentResultEvent event) {
        if (event == null || event.getOrderId() == null) {
            return;
        }

        if (event.isSuccess()) {
            orderMapper.updateStatusIfCurrentIn(
                    event.getOrderId(),
                    List.of(OrderStatus.CREATED.name(), OrderStatus.PAY_FAILED.name()),
                    OrderStatus.PAID.name(),
                    null
            );
            return;
        }

        orderMapper.updateStatusIfCurrentIn(
                event.getOrderId(),
                List.of(OrderStatus.CREATED.name(), OrderStatus.PAY_FAILED.name()),
                OrderStatus.PAY_FAILED.name(),
                defaultText(event.getReason(), "Payment failed")
        );
    }

    private ProductDetailPayload loadAndValidateProduct(Long productId) {
        ProductDetailPayload product = productServiceClient.getProduct(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        if (product.getStatus() == null || product.getStatus() != 1 || product.getActivityId() == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_AVAILABLE);
        }

        LocalDateTime now = LocalDateTime.now();
        if (product.getSeckillStartTime() != null && now.isBefore(product.getSeckillStartTime())) {
            throw new BusinessException(ErrorCode.SECKILL_NOT_STARTED);
        }
        if (product.getSeckillEndTime() != null && now.isAfter(product.getSeckillEndTime())) {
            throw new BusinessException(ErrorCode.SECKILL_ALREADY_ENDED);
        }
        return product;
    }

    private Order buildPendingOrder(Long userId, ProductDetailPayload product) {
        long orderId = snowflakeIdGenerator.nextId();
        Order order = new Order();
        order.setOrderId(orderId);
        order.setOrderNo("FS" + orderId);
        order.setUserId(userId);
        order.setProductId(product.getProductId());
        order.setActivityId(product.getActivityId());
        order.setQuantity(DEFAULT_QUANTITY);
        order.setOrderAmount(resolveOrderAmount(product));
        order.setOrderStatus(OrderStatus.PENDING_STOCK.name());
        order.setStatusReason("Awaiting stock confirmation");
        return order;
    }

    private BigDecimal resolveOrderAmount(ProductDetailPayload product) {
        return product.getSeckillPrice() == null ? product.getPrice() : product.getSeckillPrice();
    }

    private ReserveStockRequest buildReserveRequest(Order order) {
        ReserveStockRequest request = new ReserveStockRequest();
        request.setOrderId(order.getOrderId());
        request.setUserId(order.getUserId());
        request.setProductId(order.getProductId());
        request.setActivityId(order.getActivityId());
        request.setQuantity(order.getQuantity());
        request.setPurchaseLimit(orderProperties.getPurchaseLimit());
        return request;
    }

    private StockConfirmCommand buildStockConfirmCommand(Order order) {
        StockConfirmCommand command = new StockConfirmCommand();
        command.setOrderId(order.getOrderId());
        command.setOrderNo(order.getOrderNo());
        command.setUserId(order.getUserId());
        command.setProductId(order.getProductId());
        command.setActivityId(order.getActivityId());
        command.setQuantity(order.getQuantity());
        command.setOrderAmount(order.getOrderAmount());
        return command;
    }

    private BusinessException mapReserveFailure(ReserveStockResponse response) {
        if ("LIMIT_EXCEEDED".equals(response.getCode())) {
            return new BusinessException(ErrorCode.DUPLICATE_ORDER);
        }
        if ("SOLD_OUT".equals(response.getCode())) {
            return new BusinessException(ErrorCode.SOLD_OUT);
        }
        return new BusinessException(ErrorCode.REMOTE_SERVICE_ERROR);
    }

    private void releaseReservedStock(Long orderId, String reason) {
        try {
            ReleaseStockRequest request = new ReleaseStockRequest();
            request.setOrderId(orderId);
            request.setReason(reason);
            inventoryServiceClient.releaseStock(request);
        } catch (Exception ex) {
            log.warn("Failed to release reserved stock. orderId={}", orderId, ex);
        }
    }

    private Order requireOrder(Long orderId) {
        Order order = orderMapper.findByOrderId(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    private String defaultText(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }
}
