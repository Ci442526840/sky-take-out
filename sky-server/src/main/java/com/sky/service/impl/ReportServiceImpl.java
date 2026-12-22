package com.sky.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sky.dto.GoodsSalesDTO;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    private List<LocalDate> getDateList(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        LocalDate current = begin;
        while (!current.isAfter(end)) {
            dateList.add(current);
            current = current.plusDays(1);
        }
        return dateList;
    }

    /**
     * 营业额报表
     */
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = getDateList(begin, end);
        List<String> dateStrList = dates.stream().map(LocalDate::toString).collect(Collectors.toList());

        List<Map<String, Object>> rows = orderMapper.selectTurnoverByDateRange(begin, end.plusDays(1));
        Map<String, BigDecimal> turnoverMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            turnoverMap.put(row.get("date").toString(), new BigDecimal(row.get("turnover").toString()));
        }

        List<String> turnoverList = new ArrayList<>();
        for (String dateStr : dateStrList) {
            BigDecimal v = turnoverMap.getOrDefault(dateStr, BigDecimal.ZERO);
            turnoverList.add(v.toPlainString());
        }

        return TurnoverReportVO.builder()
                .dateList(String.join(",", dateStrList))
                .turnoverList(String.join(",", turnoverList))
                .build();
    }

    /**
     * 用户统计
     */
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = getDateList(begin, end);
        List<String> dateStrList = dates.stream().map(LocalDate::toString).collect(Collectors.toList());

        List<Map<String, Object>> rows = userMapper.selectNewUserCountsByDateRange(begin, end.plusDays(1));
        Map<String, Integer> newUserMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            newUserMap.put(row.get("date").toString(), Integer.valueOf(row.get("newUsers").toString()));
        }

        Long before = userMapper.countUsersBefore(begin);
        long total = before == null ? 0L : before;

        List<String> newUserList = new ArrayList<>();
        List<String> totalUserList = new ArrayList<>();
        for (String dateStr : dateStrList) {
            int newCount = newUserMap.getOrDefault(dateStr, 0);
            total += newCount;
            newUserList.add(String.valueOf(newCount));
            totalUserList.add(String.valueOf(total));
        }

        return UserReportVO.builder()
                .dateList(String.join(",", dateStrList))
                .newUserList(String.join(",", newUserList))
                .totalUserList(String.join(",", totalUserList))
                .build();
    }

    /**
     * 订单统计
     */
    public OrderReportVO ordersStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = getDateList(begin, end);
        List<String> dateStrList = dates.stream().map(LocalDate::toString).collect(Collectors.toList());

        List<Map<String, Object>> rows = orderMapper.selectOrderCountsByDateRange(begin, end.plusDays(1));
        Map<String, Integer> orderCountMap = new HashMap<>();
        Map<String, Integer> validOrderCountMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String date = row.get("date").toString();
            orderCountMap.put(date, Integer.valueOf(row.get("orderCount").toString()));
            validOrderCountMap.put(date, Integer.valueOf(row.get("validOrderCount").toString()));
        }

        List<String> orderCountList = new ArrayList<>();
        List<String> validOrderCountList = new ArrayList<>();
        int totalOrderCount = 0;
        int validOrderCount = 0;
        for (String dateStr : dateStrList) {
            int orderCount = orderCountMap.getOrDefault(dateStr, 0);
            int validCount = validOrderCountMap.getOrDefault(dateStr, 0);
            orderCountList.add(String.valueOf(orderCount));
            validOrderCountList.add(String.valueOf(validCount));
            totalOrderCount += orderCount;
            validOrderCount += validCount;
        }

        double orderCompletionRate = totalOrderCount == 0 ? 0.0
                : BigDecimal.valueOf(validOrderCount)
                        .divide(BigDecimal.valueOf(totalOrderCount), 2, RoundingMode.HALF_UP)
                        .doubleValue();

        return OrderReportVO.builder()
                .dateList(String.join(",", dateStrList))
                .orderCountList(String.join(",", orderCountList))
                .validOrderCountList(String.join(",", validOrderCountList))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /**
     * 销量排名top10
     */
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {
        List<GoodsSalesDTO> list = orderDetailMapper.getSalesTop10(begin, end.plusDays(1));
        List<String> nameList = new ArrayList<>();
        List<String> numberList = new ArrayList<>();
        for (GoodsSalesDTO item : list) {
            nameList.add(item.getName());
            numberList.add(String.valueOf(item.getNumber()));
        }
        return SalesTop10ReportVO.builder()
                .nameList(String.join(",", nameList))
                .numberList(String.join(",", numberList))
                .build();
    }
}
