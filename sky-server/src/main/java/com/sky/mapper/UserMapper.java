package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {

    int insert(User record);

    /**
     * 根据id查询用户
     */
    @Select("select * from user where id = #{id}")
    User getById(Long id);

    /**
     * 微信登录
     */
    @Select("select * from user where openid = #{openid}")
    User getUserByOpenId(String openid);

    /**
     * 按日期统计新增用户数（end 为开区间）
     */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m-%d') AS date, COUNT(*) AS newUsers " +
            "FROM user " +
            "WHERE create_time >= #{begin} AND create_time < #{end} " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d')")
    List<Map<String, Object>> selectNewUserCountsByDateRange(LocalDate begin, LocalDate end);

    /**
     * 统计指定日期之前的用户总量
     */
    @Select("SELECT COUNT(*) FROM user WHERE create_time < #{date}")
    Long countUsersBefore(LocalDate date);

    /**
     * 统计指定日期范围内新增用户数（end 为开区间）
     */
    @Select("SELECT COUNT(*) FROM user WHERE create_time >= #{begin} AND create_time < #{end}")
    Long countUsersByDateRange(LocalDate begin, LocalDate end);
}
