package com.sky.task;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.sky.constant.MessageConstant;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 处理超时订单，如果用户下单未支付超过15分钟，则自动取消订单
     */
    @Scheduled(cron = "0 * * * * ?")
    public void handleTimeoutOrder() {
        log.info("定时任务开始运行,{}", new Date());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
        List<Orders> orderList = orderMapper.getTimeoutOrder(Orders.PENDING_PAYMENT, time);
        if (orderList != null || !orderList.isEmpty()) {
            for (Orders orders : orderList) {
                orders.setStatus(Orders.CANCELLED);
                orders.setCancelTime(LocalDateTime.now());
                orders.setCancelReason(MessageConstant.ORDER_OVER_TIME);
                orderMapper.update(orders);
            }
        }
    }

    /**
     * 处理派送订单
     * 每天凌晨1点查询派送中的订单，并改成已完成
     */
    @Scheduled(cron = "* * 1 * * ?")
    public void handleDeliveryOrder() {
        log.info("定时任务开始运行,{}", new Date());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> orderList = orderMapper.getTimeoutOrder(Orders.DELIVERY_IN_PROGRESS, time);
        if (orderList != null || !orderList.isEmpty()) {
            for (Orders orders : orderList) {
                orders.setStatus(Orders.COMPLETED);
                orderMapper.update(orders);
            }
        }
    }
}
