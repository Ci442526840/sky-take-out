package com.sky.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class WorkspaceServiceImpl implements WorkspaceService {
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 查询今日运营数据
     */
    public BusinessDataVO getBusinessData() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        BigDecimal turnover = orderMapper.getTurnoverByDateRange(today, tomorrow);
        Long totalOrders = orderMapper.countOrdersByDateRange(today, tomorrow);
        Long validOrders = orderMapper.countValidOrdersByDateRange(today, tomorrow);
        Long newUsers = userMapper.countUsersByDateRange(today, tomorrow);

        int total = totalOrders == null ? 0 : totalOrders.intValue();
        int valid = validOrders == null ? 0 : validOrders.intValue();

        double orderCompletionRate = total == 0 ? 0.0
                : BigDecimal.valueOf(valid)
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                        .doubleValue();

        double unitPrice = valid == 0 || turnover == null ? 0.0
                : turnover.divide(BigDecimal.valueOf(valid), 2, RoundingMode.HALF_UP)
                        .doubleValue();

        return BusinessDataVO.builder()
                .turnover(turnover == null ? 0.0 : turnover.setScale(2, RoundingMode.HALF_UP).doubleValue())
                .validOrderCount(valid)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers == null ? 0 : newUsers.intValue())
                .build();
    }

    /**
     * 查询菜品总览
     */
    public DishOverViewVO getOverviewDishes() {
        return DishOverViewVO.builder()
                .sold(nvl(dishMapper.countByStatus(1)))
                .discontinued(nvl(dishMapper.countByStatus(0)))
                .build();
    }

    /**
     * 查询套餐总览
     */
    public SetmealOverViewVO getOverviewSetmeals() {
        return SetmealOverViewVO.builder()
                .sold(nvl(setmealMapper.countByStatus(1)))
                .discontinued(nvl(setmealMapper.countByStatus(0)))
                .build();
    }

    /**
     * 查询订单管理数据
     */
    public OrderOverViewVO getOverviewOrders() {
        Long allOrders = orderMapper.countAllOrders();
        return OrderOverViewVO.builder()
                .allOrders(allOrders == null ? 0 : allOrders.intValue())
                .waitingOrders(nvl(orderMapper.countStatus(Orders.TO_BE_CONFIRMED)))
                .deliveredOrders(nvl(orderMapper.countStatus(Orders.CONFIRMED)))
                .completedOrders(nvl(orderMapper.countStatus(Orders.COMPLETED)))
                .cancelledOrders(nvl(orderMapper.countStatus(Orders.CANCELLED)))
                .build();
    }

    private int nvl(Integer value) {
        return value == null ? 0 : value;
    }
}
