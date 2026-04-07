package com.flashsale.paymentservice.service.impl;

import com.flashsale.common.mq.PaymentResultEvent;
import com.flashsale.common.payment.PaymentSubmitRequest;
import com.flashsale.common.payment.PaymentSubmitResponse;
import com.flashsale.paymentservice.config.PaymentProperties;
import com.flashsale.paymentservice.domain.Payment;
import com.flashsale.paymentservice.dto.response.PaymentQueryResponse;
import com.flashsale.paymentservice.exception.BusinessException;
import com.flashsale.paymentservice.exception.ErrorCode;
import com.flashsale.paymentservice.mapper.PaymentMapper;
import com.flashsale.paymentservice.mq.PaymentResultProducer;
import com.flashsale.paymentservice.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);
    private static final String PAYMENT_STATUS_SUCCESS = "SUCCESS";
    private static final String PAYMENT_STATUS_FAILED = "FAILED";
    private static final String NOTIFY_STATUS_PENDING = "PENDING";

    private final PaymentMapper paymentMapper;
    private final PaymentResultProducer paymentResultProducer;
    private final PaymentProperties properties;

    public PaymentServiceImpl(
            PaymentMapper paymentMapper,
            PaymentResultProducer paymentResultProducer,
            PaymentProperties properties) {
        this.paymentMapper = paymentMapper;
        this.paymentResultProducer = paymentResultProducer;
        this.properties = properties;
    }

    @Override
    @Transactional
    public PaymentSubmitResponse submitPayment(PaymentSubmitRequest request) {
        validateRequest(request);

        String finalStatus = resolveFinalStatus(request);
        String lastError = PAYMENT_STATUS_SUCCESS.equals(finalStatus) ? null : "Simulated payment failure";

        Payment payment = paymentMapper.findByOrderId(request.getOrderId());
        boolean idempotent = false;
        boolean shouldDispatch = true;
        if (payment == null) {
            payment = buildPayment(request, finalStatus, lastError);
            paymentMapper.insert(payment);
        } else if (finalStatus.equals(payment.getPaymentStatus()) && "SENT".equals(payment.getNotifyStatus())) {
            idempotent = true;
            shouldDispatch = false;
        } else if (finalStatus.equals(payment.getPaymentStatus())) {
            idempotent = true;
        } else {
            paymentMapper.updateResult(payment.getPaymentId(), finalStatus, NOTIFY_STATUS_PENDING, lastError);
            payment = paymentMapper.findByOrderId(request.getOrderId());
        }

        if (shouldDispatch) {
            dispatchAfterCommit(payment);
        }
        return buildSubmitResponse(payment, idempotent);
    }

    @Override
    public PaymentQueryResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentMapper.findByOrderId(orderId);
        if (payment == null) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND);
        }
        return PaymentQueryResponse.from(payment);
    }

    @Override
    @Scheduled(fixedDelayString = "${app.payment.notify-retry-delay-ms}")
    public void retryPendingNotifications() {
        List<Payment> payments = paymentMapper.findPendingNotifications(properties.getNotifyRetryBatchSize());
        for (Payment payment : payments) {
            dispatchPaymentResult(payment);
        }
    }

    private void validateRequest(PaymentSubmitRequest request) {
        if (request == null
                || request.getOrderId() == null
                || request.getUserId() == null
                || request.getPaymentAmount() == null
                || request.getPaymentAmount().signum() <= 0) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }
    }

    private Payment buildPayment(PaymentSubmitRequest request, String finalStatus, String lastError) {
        Payment payment = new Payment();
        payment.setPaymentNo("PAY" + request.getOrderId());
        payment.setOrderId(request.getOrderId());
        payment.setUserId(request.getUserId());
        payment.setPaymentAmount(request.getPaymentAmount());
        payment.setPaymentStatus(finalStatus);
        payment.setNotifyStatus(NOTIFY_STATUS_PENDING);
        payment.setRetryCount(0);
        payment.setLastError(lastError);
        return payment;
    }

    private String resolveFinalStatus(PaymentSubmitRequest request) {
        return Boolean.FALSE.equals(request.getSimulateSuccess())
                ? PAYMENT_STATUS_FAILED
                : PAYMENT_STATUS_SUCCESS;
    }

    private PaymentSubmitResponse buildSubmitResponse(Payment payment, boolean idempotent) {
        PaymentSubmitResponse response = new PaymentSubmitResponse();
        response.setPaymentId(payment.getPaymentId());
        response.setPaymentNo(payment.getPaymentNo());
        response.setOrderId(payment.getOrderId());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setMessage(idempotent ? "Payment request already accepted" : "Payment accepted");
        response.setIdempotent(idempotent);
        return response;
    }

    private void dispatchAfterCommit(Payment payment) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            dispatchPaymentResult(payment);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                dispatchPaymentResult(payment);
            }
        });
    }

    private void dispatchPaymentResult(Payment payment) {
        // Send the final payment event only after the row is committed, so order-service never sees uncommitted state.
        CompletableFuture<Void> future = paymentResultProducer.send(buildPaymentResultEvent(payment));
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.warn("Failed to send payment result. paymentId={}", payment.getPaymentId(), ex);
                paymentMapper.markNotifyPending(payment.getPaymentId(), ex.getMessage());
                return;
            }
            paymentMapper.markNotifySent(payment.getPaymentId());
        });
    }

    private PaymentResultEvent buildPaymentResultEvent(Payment payment) {
        PaymentResultEvent event = new PaymentResultEvent();
        event.setPaymentId(payment.getPaymentId());
        event.setPaymentNo(payment.getPaymentNo());
        event.setOrderId(payment.getOrderId());
        event.setUserId(payment.getUserId());
        event.setPaymentAmount(payment.getPaymentAmount());
        event.setSuccess(PAYMENT_STATUS_SUCCESS.equals(payment.getPaymentStatus()));
        event.setPaymentStatus(payment.getPaymentStatus());
        event.setReason(payment.getLastError());
        return event;
    }
}
