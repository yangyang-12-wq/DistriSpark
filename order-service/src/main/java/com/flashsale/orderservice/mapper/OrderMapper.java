package com.flashsale.orderservice.mapper;

import com.flashsale.orderservice.domain.Order;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper {

    int insert(Order order);

    Order findByOrderId(@Param("orderId") Long orderId);

    Order findByUserIdAndProductIdAndActivityId(
            @Param("userId") Long userId,
            @Param("productId") Long productId,
            @Param("activityId") Long activityId);

    List<Order> findByUserId(@Param("userId") Long userId);

    int updateStatusIfCurrentIn(
            @Param("orderId") Long orderId,
            @Param("currentStatuses") List<String> currentStatuses,
            @Param("nextStatus") String nextStatus,
            @Param("statusReason") String statusReason);
}
