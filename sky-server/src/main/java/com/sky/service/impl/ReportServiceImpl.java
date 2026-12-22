package com.sky.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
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

    private Map<String, BigDecimal> toBigDecimalMap(List<Map<String, Object>> rows, String valueKey) {
        Map<String, BigDecimal> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            result.put(row.get("date").toString(), new BigDecimal(row.get(valueKey).toString()));
        }
        return result;
    }

    private Map<String, Integer> toIntMap(List<Map<String, Object>> rows, String valueKey) {
        Map<String, Integer> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            result.put(row.get("date").toString(), Integer.valueOf(row.get(valueKey).toString()));
        }
        return result;
    }

    private void setCell(XSSFRow row, int column, Object value) {
        XSSFCell cell = row.getCell(column);
        if (cell == null) {
            cell = row.createCell(column);
        }
        if (value instanceof Integer) {
            cell.setCellValue((Integer) value);
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(String.valueOf(value));
        }
    }

    /**
     * 营业额报表
     */
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = getDateList(begin, end);
        List<String> dateStrList = dates.stream().map(LocalDate::toString).collect(Collectors.toList());

        List<Map<String, Object>> rows = orderMapper.selectTurnoverByDateRange(begin, end.plusDays(1));
        Map<String, BigDecimal> turnoverMap = toBigDecimalMap(rows, "turnover");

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
        Map<String, Integer> newUserMap = toIntMap(rows, "newUsers");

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
        Map<String, Integer> orderCountMap = toIntMap(rows, "orderCount");
        Map<String, Integer> validOrderCountMap = toIntMap(rows, "validOrderCount");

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

    /**
     * 导出运营数据报表：填充最近30天数据到模板并写回响应流
     */
    public void export(HttpServletResponse response) throws IOException {
        LocalDate end = LocalDate.now();
        LocalDate begin = end.minusDays(29);
        LocalDate endExclusive = end.plusDays(1);
        List<LocalDate> dates = getDateList(begin, end);

        Map<String, BigDecimal> turnoverMap = toBigDecimalMap(
                orderMapper.selectTurnoverByDateRange(begin, endExclusive), "turnover");
        List<Map<String, Object>> orderRows = orderMapper.selectOrderCountsByDateRange(begin, endExclusive);
        Map<String, Integer> orderCountMap = toIntMap(orderRows, "orderCount");
        Map<String, Integer> validOrderCountMap = toIntMap(orderRows, "validOrderCount");
        Map<String, Integer> newUserMap = toIntMap(
                userMapper.selectNewUserCountsByDateRange(begin, endExclusive), "newUsers");

        try (InputStream in = new ClassPathResource("template/运营数据报表模板.xlsx").getInputStream();
                XSSFWorkbook workbook = new XSSFWorkbook(in)) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            XSSFRow overviewRow1 = sheet.getRow(3);
            XSSFRow overviewRow2 = sheet.getRow(4);

            BigDecimal totalTurnover = BigDecimal.ZERO;
            int totalOrders = 0;
            int totalValidOrders = 0;
            int totalNewUsers = 0;

            for (int i = 0; i < dates.size(); i++) {
                String dateStr = dates.get(i).toString();
                BigDecimal turnover = turnoverMap.getOrDefault(dateStr, BigDecimal.ZERO);
                int orderCount = orderCountMap.getOrDefault(dateStr, 0);
                int validCount = validOrderCountMap.getOrDefault(dateStr, 0);
                int newUsers = newUserMap.getOrDefault(dateStr, 0);
                double completionRate = orderCount == 0 ? 0.0 : validCount / (double) orderCount;
                double unitPrice = validCount == 0 ? 0.0
                        : turnover.divide(BigDecimal.valueOf(validCount), 2, RoundingMode.HALF_UP).doubleValue();

                totalTurnover = totalTurnover.add(turnover);
                totalOrders += orderCount;
                totalValidOrders += validCount;
                totalNewUsers += newUsers;

                XSSFRow row = sheet.getRow(7 + i);
                if (row == null) {
                    row = sheet.createRow(7 + i);
                }
                setCell(row, 1, dateStr);
                setCell(row, 2, turnover.doubleValue());
                setCell(row, 3, validCount);
                setCell(row, 4, completionRate);
                setCell(row, 5, unitPrice);
                setCell(row, 6, newUsers);
            }

            double totalCompletionRate = totalOrders == 0 ? 0.0 : totalValidOrders / (double) totalOrders;
            double totalUnitPrice = totalValidOrders == 0 ? 0.0
                    : totalTurnover.divide(BigDecimal.valueOf(totalValidOrders), 2, RoundingMode.HALF_UP).doubleValue();

            setCell(overviewRow1, 2, totalTurnover.doubleValue());
            setCell(overviewRow1, 4, totalCompletionRate);
            setCell(overviewRow1, 6, totalNewUsers);
            setCell(overviewRow2, 2, totalValidOrders);
            setCell(overviewRow2, 4, totalUnitPrice);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("运营数据报表.xlsx", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition",
                    "attachment;filename=" + fileName + ";filename*=utf-8''" + fileName);
            workbook.write(response.getOutputStream());
        }
    }
}
