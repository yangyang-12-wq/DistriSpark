package com.flashsale.orderservice.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.flashsale.common.response.ApiResponse;
import com.flashsale.orderservice.dto.request.PayOrderRequest;
import com.flashsale.orderservice.dto.request.SeckillOrderRequest;
import com.flashsale.orderservice.dto.response.OrderQueryResponse;
import com.flashsale.orderservice.dto.response.PayOrderResponse;
import com.flashsale.orderservice.dto.response.SeckillSubmitResponse;
import com.flashsale.orderservice.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/seckill")
    @SentinelResource(value = "submitSeckillOrder", blockHandler = "submitSeckillOrderBlocked", fallback = "submitSeckillOrderFallback")
    public ApiResponse<SeckillSubmitResponse> submitSeckillOrder(@Valid @RequestBody SeckillOrderRequest request) {
        return ApiResponse.success(orderService.submitSeckillOrder(request));
    }

    public ApiResponse<SeckillSubmitResponse> submitSeckillOrderBlocked(SeckillOrderRequest request, BlockException ex) {
        return ApiResponse.error(429, "submit order is rate limited");
    }

    public ApiResponse<SeckillSubmitResponse> submitSeckillOrderFallback(SeckillOrderRequest request, Throwable ex) {
        return ApiResponse.error(503, "submit order fallback");
    }

    @PostMapping("/{orderId}/pay")
    public ApiResponse<PayOrderResponse> payOrder(
            @PathVariable @Positive Long orderId,
            @Valid @RequestBody PayOrderRequest request) {
        return ApiResponse.success(orderService.payOrder(orderId, request));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderQueryResponse> getOrderById(@PathVariable @Positive Long orderId) {
        return ApiResponse.success(orderService.getOrderById(orderId));
    }

    @GetMapping
    public ApiResponse<List<OrderQueryResponse>> listOrdersByUserId(@RequestParam @Positive Long userId) {
        return ApiResponse.success(orderService.listOrdersByUserId(userId));
    }
}
