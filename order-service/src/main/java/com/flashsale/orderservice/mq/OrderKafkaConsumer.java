package com.flashsale.orderservice.mq;

import com.flashsale.common.mq.PaymentResultEvent;
import com.flashsale.common.mq.StockResultEvent;
import com.flashsale.orderservice.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderKafkaConsumer {

    private final OrderService orderService;

    public OrderKafkaConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(
            topics = "${app.order.stock-result-topic}",
            containerFactory = "stockResultKafkaListenerContainerFactory"
    )
    public void consumeStockResult(StockResultEvent event) {
        orderService.handleStockResult(event);
    }

    @KafkaListener(
            topics = "${app.order.stock-result-dlt-topic}",
            containerFactory = "stockResultDeadLetterKafkaListenerContainerFactory"
    )
    public void consumeStockResultDeadLetter(StockResultEvent event) {
        orderService.handleStockResult(event);
    }

    @KafkaListener(
            topics = "${app.order.payment-result-topic}",
            containerFactory = "paymentResultKafkaListenerContainerFactory"
    )
    public void consumePaymentResult(PaymentResultEvent event) {
        orderService.handlePaymentResult(event);
    }

    @KafkaListener(
            topics = "${app.order.payment-result-dlt-topic}",
            containerFactory = "paymentResultDeadLetterKafkaListenerContainerFactory"
    )
    public void consumePaymentResultDeadLetter(PaymentResultEvent event) {
        orderService.handlePaymentResult(event);
    }
}
