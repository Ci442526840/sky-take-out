package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.vo.OrderStatisticsVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface OrderMapper {

    /**
     * 插入订单，自增主键回填到 orders.id
     */
    int insert(Orders orders);

    /**
     * 根据订单号查询订单
     *
     * @param orderNumber
     */
    @Select("SELECT * FROM orders WHERE number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     *
     * @param orders
     */
    void update(Orders orders);

    /**
     * 分页查询订单
     *
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据id查询订单
     *
     * @param orderId
     * @return
     */
    @Select("SELECT * FROM orders WHERE id = #{orderId}")
    Orders getOrderById(Long orderId);

    /**
     * 各个状态的订单数量统计
     *
     * @return
     */
    @Select("SELECT COUNT(*) FROM orders WHERE status = #{status}")
    Integer countStatus(Integer status);

    /**
     * 处理订单列表
     */
    @Select("SELECT * FROM orders WHERE status = #{status} AND order_time < #{time}")
    List<Orders> getTimeoutOrder(Integer status, LocalDateTime time);

    /**
     * 根据开始和结束日期查询订单并统计营业额
     */
    @Select("SELECT DATE_FORMAT(order_time, '%Y-%m-%d') AS date, " +
            "       IFNULL(SUM(amount), 0) AS turnover " +
            "FROM orders " +
            "WHERE status = 5 AND order_time >= #{begin} AND order_time < #{end} " +
            "GROUP BY DATE_FORMAT(order_time, '%Y-%m-%d')")
    List<Map<String, Object>> selectTurnoverByDateRange(LocalDate begin, LocalDate end);

    /**
     * 按日期统计订单数和有效订单数（status = 5），end 为开区间
     */
    @Select("SELECT DATE_FORMAT(order_time, '%Y-%m-%d') AS date, " +
            "       COUNT(*) AS orderCount, " +
            "       SUM(CASE WHEN status = 5 THEN 1 ELSE 0 END) AS validOrderCount " +
            "FROM orders " +
            "WHERE order_time >= #{begin} AND order_time < #{end} " +
            "GROUP BY DATE_FORMAT(order_time, '%Y-%m-%d')")
    List<Map<String, Object>> selectOrderCountsByDateRange(LocalDate begin, LocalDate end);

    /**
     * 统计指定日期范围内的订单数（end 为开区间）
     */
    @Select("SELECT COUNT(*) FROM orders WHERE order_time >= #{begin} AND order_time < #{end}")
    Long countOrdersByDateRange(LocalDate begin, LocalDate end);

    /**
     * 统计指定日期范围内已完成订单数（end 为开区间）
     */
    @Select("SELECT COUNT(*) FROM orders WHERE status = 5 AND order_time >= #{begin} AND order_time < #{end}")
    Long countValidOrdersByDateRange(LocalDate begin, LocalDate end);

    /**
     * 统计指定日期范围内的营业额（end 为开区间）
     */
    @Select("SELECT IFNULL(SUM(amount), 0) FROM orders WHERE status = 5 AND order_time >= #{begin} AND order_time < #{end}")
    BigDecimal getTurnoverByDateRange(LocalDate begin, LocalDate end);

    /**
     * 统计全部订单数
     */
    @Select("SELECT COUNT(*) FROM orders")
    Long countAllOrders();
}
