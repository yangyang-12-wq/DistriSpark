package com.flashsale.orderservice.service;

import com.flashsale.common.mq.PaymentResultEvent;
import com.flashsale.common.mq.StockResultEvent;
import com.flashsale.orderservice.dto.request.PayOrderRequest;
import com.flashsale.orderservice.dto.request.SeckillOrderRequest;
import com.flashsale.orderservice.dto.response.OrderQueryResponse;
import com.flashsale.orderservice.dto.response.PayOrderResponse;
import com.flashsale.orderservice.dto.response.SeckillSubmitResponse;

import java.util.List;

public interface OrderService {

    SeckillSubmitResponse submitSeckillOrder(SeckillOrderRequest request);

    PayOrderResponse payOrder(Long orderId, PayOrderRequest request);

    OrderQueryResponse getOrderById(Long orderId);

    List<OrderQueryResponse> listOrdersByUserId(Long userId);

    void handleStockResult(StockResultEvent event);

    void handlePaymentResult(PaymentResultEvent event);
}
