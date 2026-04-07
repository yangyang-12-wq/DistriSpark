package com.flashsale.paymentservice.mapper;

import com.flashsale.paymentservice.domain.Payment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PaymentMapper {

    int insert(Payment payment);

    Payment findByOrderId(@Param("orderId") Long orderId);

    int updateResult(
            @Param("paymentId") Long paymentId,
            @Param("paymentStatus") String paymentStatus,
            @Param("notifyStatus") String notifyStatus,
            @Param("lastError") String lastError);

    int markNotifySent(@Param("paymentId") Long paymentId);

    int markNotifyPending(
            @Param("paymentId") Long paymentId,
            @Param("lastError") String lastError);

    List<Payment> findPendingNotifications(@Param("limit") Integer limit);
}
