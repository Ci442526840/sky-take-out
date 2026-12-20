package com.sky.controller.admin;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

/**
 * 菜品管理
 */
@RestController
@RequestMapping("/admin/dish")
@Api(tags = "菜品管理")
@Slf4j
public class DishController {
    @Autowired
    private DishService dishService;


    /**
     * 分页查询菜品列表
     *
     * @param DishPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "分页查询菜品列表", notes = "分页查询菜品列表")
    public Result<PageResult<DishVO>> getMethodName(DishPageQueryDTO dishPageQueryDTO) {
        log.info("分页查询菜品列表：{}", dishPageQueryDTO);
        PageResult<DishVO> pageResult = dishService.getDishPage(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 新增菜品
     *
     * @param dishDTO
     * @return
     */
    @PostMapping("")
    @ApiOperation(value = "新增菜品", notes = "新增菜品")
    @CacheEvict(value = "dishListCache", key = "#dishDTO.categoryId")
    public Result<String> postMethodName(@RequestBody DishDTO dishDTO) {
        log.info("新增菜品：{}", dishDTO);
        dishService.saveWithFlavor(dishDTO);
        return Result.success();
    }

    /**
     * 批量删除未起售或未被套餐包含的菜品
     *
     * @param ids
     * @return
     */
    @DeleteMapping("")
    @ApiOperation(value = "批量删除菜品", notes = "批量删除菜品")
    @ApiImplicitParam(name = "ids", value = "菜品id列表", required = true, dataType = "List<Long>")
    @CacheEvict(value = "dishListCache", allEntries = true)
    public Result<String> deleteDish(@RequestParam List<Long> ids) {
        log.info("批量删除菜品：{}", ids);
        dishService.deleteDishByIds(ids);
        return Result.success();
    }

    /**
     * 启售、禁售菜品
     *
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("启售禁售菜品")
    @CacheEvict(value = "dishListCache", allEntries = true)
    public Result<String> startOrStop(@PathVariable("status") Integer status, @RequestParam Long id) {
        dishService.startOrStop(status, id);
        return Result.success();
    }

    /**
     * 根据id查询菜品和口味
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "根据id查询菜品和口味", notes = "根据id查询菜品和口味")
    public Result<DishVO> getMethodName(@PathVariable Long id) {
        DishVO dishVO = dishService.getDishById(id);
        return Result.success(dishVO);
    }

    /**
     * 修改菜品信息
     *
     * @param DishDTO
     */
    @PutMapping("")
    @ApiOperation(value = "修改菜品信息", notes = "修改菜品信息")
    @CacheEvict(value = "dishListCache", allEntries = true)
    public Result<String> updateById(@RequestBody DishDTO dishDTO) {
        dishService.updateWithFlavor(dishDTO);
        return Result.success();
    }

    /**
     * 根据分类id查询菜品
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<Dish>> list(Long categoryId) {
        List<Dish> list = dishService.list(categoryId);
        return Result.success(list);
    }
}
