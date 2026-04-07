package com.flashsale.paymentservice;

import com.flashsale.common.payment.PaymentSubmitRequest;
import com.flashsale.common.payment.PaymentSubmitResponse;
import com.flashsale.paymentservice.config.PaymentProperties;
import com.flashsale.paymentservice.domain.Payment;
import com.flashsale.paymentservice.mapper.PaymentMapper;
import com.flashsale.paymentservice.mq.PaymentResultProducer;
import com.flashsale.paymentservice.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentMapper paymentMapper;

    @Mock
    private PaymentResultProducer paymentResultProducer;

    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        PaymentProperties paymentProperties = new PaymentProperties();
        paymentProperties.setNotifyRetryBatchSize(10);
        paymentService = new PaymentServiceImpl(paymentMapper, paymentResultProducer, paymentProperties);
    }

    @Test
    void submitPaymentShouldInsertNewPaymentAndSendEvent() {
        when(paymentMapper.findByOrderId(1001L)).thenReturn(null);
        when(paymentResultProducer.send(any())).thenReturn(CompletableFuture.completedFuture(null));

        PaymentSubmitResponse response = paymentService.submitPayment(buildRequest(true));

        assertEquals("SUCCESS", response.getPaymentStatus());
        assertFalse(response.isIdempotent());
        verify(paymentMapper).insert(any(Payment.class));
        verify(paymentResultProducer).send(any());
        verify(paymentMapper).markNotifySent(any());
    }

    @Test
    void submitPaymentShouldBeIdempotentWhenAlreadySucceeded() {
        when(paymentMapper.findByOrderId(1001L)).thenReturn(buildPayment("SUCCESS", "SENT"));

        PaymentSubmitResponse response = paymentService.submitPayment(buildRequest(true));

        assertTrue(response.isIdempotent());
        verify(paymentMapper, never()).insert(any(Payment.class));
    }

    @Test
    void submitPaymentShouldUpdateExistingFailedPaymentOnRetry() {
        Payment failedPayment = buildPayment("FAILED", "SENT");
        Payment successPayment = buildPayment("SUCCESS", "PENDING");
        when(paymentMapper.findByOrderId(1001L)).thenReturn(failedPayment, successPayment);
        when(paymentResultProducer.send(any())).thenReturn(CompletableFuture.completedFuture(null));

        PaymentSubmitResponse response = paymentService.submitPayment(buildRequest(true));

        assertEquals("SUCCESS", response.getPaymentStatus());
        verify(paymentMapper).updateResult(eq(1L), eq("SUCCESS"), eq("PENDING"), eq(null));
    }

    @Test
    void retryPendingNotificationsShouldResendPendingPayments() {
        when(paymentMapper.findPendingNotifications(10)).thenReturn(List.of(buildPayment("SUCCESS", "PENDING")));
        when(paymentResultProducer.send(any())).thenReturn(CompletableFuture.completedFuture(null));

        paymentService.retryPendingNotifications();

        verify(paymentResultProducer).send(any());
    }

    private PaymentSubmitRequest buildRequest(boolean success) {
        PaymentSubmitRequest request = new PaymentSubmitRequest();
        request.setOrderId(1001L);
        request.setUserId(1L);
        request.setPaymentAmount(new BigDecimal("4599.00"));
        request.setSimulateSuccess(success);
        return request;
    }

    private Payment buildPayment(String paymentStatus, String notifyStatus) {
        Payment payment = new Payment();
        payment.setPaymentId(1L);
        payment.setPaymentNo("PAY1001");
        payment.setOrderId(1001L);
        payment.setUserId(1L);
        payment.setPaymentAmount(new BigDecimal("4599.00"));
        payment.setPaymentStatus(paymentStatus);
        payment.setNotifyStatus(notifyStatus);
        payment.setRetryCount(0);
        return payment;
    }
}
