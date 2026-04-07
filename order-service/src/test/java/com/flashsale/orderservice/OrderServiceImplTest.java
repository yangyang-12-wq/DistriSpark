package com.flashsale.orderservice;

import com.flashsale.common.inventory.ReserveStockResponse;
import com.flashsale.common.mq.PaymentResultEvent;
import com.flashsale.common.mq.StockConfirmCommand;
import com.flashsale.common.mq.StockResultEvent;
import com.flashsale.common.payment.PaymentSubmitResponse;
import com.flashsale.orderservice.client.InventoryServiceClient;
import com.flashsale.orderservice.client.PaymentServiceClient;
import com.flashsale.orderservice.client.ProductServiceClient;
import com.flashsale.orderservice.client.dto.ProductDetailPayload;
import com.flashsale.orderservice.config.OrderProperties;
import com.flashsale.orderservice.domain.Order;
import com.flashsale.orderservice.dto.request.PayOrderRequest;
import com.flashsale.orderservice.dto.request.SeckillOrderRequest;
import com.flashsale.orderservice.dto.response.PayOrderResponse;
import com.flashsale.orderservice.dto.response.SeckillSubmitResponse;
import com.flashsale.orderservice.exception.BusinessException;
import com.flashsale.orderservice.exception.ErrorCode;
import com.flashsale.orderservice.mapper.OrderMapper;
import com.flashsale.orderservice.mq.StockConfirmProducer;
import com.flashsale.orderservice.service.impl.OrderServiceImpl;
import com.flashsale.orderservice.support.OrderStatus;
import com.flashsale.orderservice.support.SnowflakeIdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private ProductServiceClient productServiceClient;

    @Mock
    private InventoryServiceClient inventoryServiceClient;

    @Mock
    private PaymentServiceClient paymentServiceClient;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private StockConfirmProducer stockConfirmProducer;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        OrderProperties orderProperties = new OrderProperties();
        orderProperties.setPurchaseLimit(1);
        orderService = new OrderServiceImpl(
                productServiceClient,
                inventoryServiceClient,
                paymentServiceClient,
                orderMapper,
                stockConfirmProducer,
                new SnowflakeIdGenerator(1, 1),
                orderProperties
        );
    }

    @Test
    void submitSeckillOrderShouldReserveStockInsertOrderAndSendConfirmMessage() {
        when(productServiceClient.getProduct(1L)).thenReturn(buildProduct());
        when(inventoryServiceClient.reserveStock(any())).thenReturn(
                ReserveStockResponse.success(1001L, 1L, 1, false)
        );
        when(stockConfirmProducer.send(any(StockConfirmCommand.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        SeckillSubmitResponse response = orderService.submitSeckillOrder(buildSeckillRequest());

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).insert(orderCaptor.capture());
        assertEquals(OrderStatus.PENDING_STOCK.name(), orderCaptor.getValue().getOrderStatus());
        assertEquals(OrderStatus.PENDING_STOCK.name(), response.getOrderStatus());
        verify(stockConfirmProducer).send(any(StockConfirmCommand.class));
    }

    @Test
    void submitSeckillOrderShouldRejectWhenLimitExceeded() {
        when(productServiceClient.getProduct(1L)).thenReturn(buildProduct());
        when(inventoryServiceClient.reserveStock(any())).thenReturn(
                ReserveStockResponse.failure("LIMIT_EXCEEDED", "purchase limit exceeded")
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> orderService.submitSeckillOrder(buildSeckillRequest())
        );

        assertEquals(ErrorCode.DUPLICATE_ORDER, exception.getErrorCode());
    }

    @Test
    void payOrderShouldDelegateToPaymentService() {
        Order order = buildOrder(OrderStatus.CREATED.name(), null);
        when(orderMapper.findByOrderId(1001L)).thenReturn(order);

        PaymentSubmitResponse paymentSubmitResponse = new PaymentSubmitResponse();
        paymentSubmitResponse.setOrderId(1001L);
        paymentSubmitResponse.setPaymentId(88L);
        paymentSubmitResponse.setPaymentNo("PAY1001");
        paymentSubmitResponse.setPaymentStatus("SUCCESS");
        paymentSubmitResponse.setMessage("Payment accepted");
        when(paymentServiceClient.submitPayment(any())).thenReturn(paymentSubmitResponse);

        PayOrderResponse response = orderService.payOrder(1001L, buildPayRequest());

        assertEquals(88L, response.getPaymentId());
        assertEquals("SUCCESS", response.getPaymentStatus());
    }

    @Test
    void handleStockResultShouldOnlyUpdatePendingStockOrder() {
        StockResultEvent event = new StockResultEvent();
        event.setOrderId(1001L);
        event.setSuccess(true);

        orderService.handleStockResult(event);

        verify(orderMapper).updateStatusIfCurrentIn(
                1001L,
                List.of(OrderStatus.PENDING_STOCK.name()),
                OrderStatus.CREATED.name(),
                null
        );
    }

    @Test
    void handlePaymentResultShouldMarkOrderPaid() {
        PaymentResultEvent event = new PaymentResultEvent();
        event.setOrderId(1001L);
        event.setSuccess(true);

        orderService.handlePaymentResult(event);

        verify(orderMapper).updateStatusIfCurrentIn(
                1001L,
                List.of(OrderStatus.CREATED.name(), OrderStatus.PAY_FAILED.name()),
                OrderStatus.PAID.name(),
                null
        );
    }

    private SeckillOrderRequest buildSeckillRequest() {
        SeckillOrderRequest request = new SeckillOrderRequest();
        request.setUserId(1L);
        request.setProductId(1L);
        return request;
    }

    private PayOrderRequest buildPayRequest() {
        PayOrderRequest request = new PayOrderRequest();
        request.setUserId(1L);
        request.setSimulateSuccess(true);
        return request;
    }

    private ProductDetailPayload buildProduct() {
        ProductDetailPayload product = new ProductDetailPayload();
        product.setProductId(1L);
        product.setPrice(new BigDecimal("4999.00"));
        product.setSeckillPrice(new BigDecimal("4599.00"));
        product.setStatus(1);
        product.setActivityId(10001L);
        product.setSeckillStartTime(LocalDateTime.now().minusMinutes(30));
        product.setSeckillEndTime(LocalDateTime.now().plusMinutes(30));
        return product;
    }

    private Order buildOrder(String status, String reason) {
        Order order = new Order();
        order.setOrderId(1001L);
        order.setOrderNo("FS1001");
        order.setUserId(1L);
        order.setProductId(1L);
        order.setActivityId(10001L);
        order.setQuantity(1);
        order.setOrderAmount(new BigDecimal("4599.00"));
        order.setOrderStatus(status);
        order.setStatusReason(reason);
        return order;
    }
}
