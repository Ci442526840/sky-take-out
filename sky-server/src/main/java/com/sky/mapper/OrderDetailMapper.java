package com.sky.mapper;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface OrderDetailMapper {
    /**
     * 批量插入订单详情内容
     */
    void insertBatch(List<OrderDetail> orderDetailList);

    /**
     * 根据订单id查询订单详情
     */
    List<OrderDetail> getByOrderId(Long orderId);

    /**
     * 查询指定日期范围内销量排名前10的商品（end 为开区间）
     */
    @Select("SELECT od.name AS name, CAST(SUM(od.number) AS SIGNED) AS number " +
            "FROM order_detail od " +
            "JOIN orders o ON od.order_id = o.id " +
            "WHERE o.status BETWEEN 2 AND 5 " +
            "  AND o.order_time >= #{begin} AND o.order_time < #{end} " +
            "GROUP BY od.name " +
            "ORDER BY number DESC " +
            "LIMIT 10")
    List<GoodsSalesDTO> getSalesTop10(LocalDate begin, LocalDate end);
}
