package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    int insert(User record);

    /**
     * 微信登录
     */
    @Select("select * from user where openid = #{openid}")
    User getUserByOpenId(String openid);
}