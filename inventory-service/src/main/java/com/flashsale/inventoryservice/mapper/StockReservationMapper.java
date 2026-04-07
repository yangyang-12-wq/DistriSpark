package com.flashsale.inventoryservice.mapper;

import com.flashsale.inventoryservice.domain.StockReservation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StockReservationMapper {

    int insert(StockReservation reservation);

    StockReservation findByOrderId(@Param("orderId") Long orderId);

    int updateStatus(
            @Param("orderId") Long orderId,
            @Param("reservationStatus") String reservationStatus,
            @Param("eventStatus") String eventStatus,
            @Param("failureReason") String failureReason);

    int markEventSent(@Param("orderId") Long orderId);

    List<StockReservation> findPendingResultEvents(@Param("limit") Integer limit);
}
