package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * 菜品管理
 */
@RestController("userShopController")
@RequestMapping("/user/shop")
@Api(tags = "店铺状态管理")
@Slf4j
public class ShopController {
    @Autowired
    private RedisTemplate redisTemplate;

    @PutMapping("/{status}")
    @ApiOperation(value = "修改店铺状态", notes = "修改店铺状态")
    public Result setShopStatus(@PathVariable("status") Integer status) {
        log.info("修改店铺状态,{}",status);
        redisTemplate.opsForValue().set("status", status);
        return Result.success();
    }

    @GetMapping("/status")
    @ApiOperation(value = "获取店铺状态", notes = "获取店铺状态")
    public Result<Integer> getShopStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get("status");
        log.info("获取店铺状态,{}",status);
        return Result.success(status);
    }
}
