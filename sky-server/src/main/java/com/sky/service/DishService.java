package com.sky.service;

import java.util.List;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

public interface DishService {
    /**
     * 分页查询菜品列表
     * 
     * @param DishPageQueryDTO
     * @return
     */
    PageResult<DishVO> getDishPage(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 新增菜品
     * 
     * @param dishDTO
     */
    void saveWithFlavor(DishDTO dishDTO);

    /**
     * 批量删除未起售或未被套餐包含的菜品
     * 
     * @param ids
     */
    void deleteDishByIds(List<Long> ids);

    /**
     * 启用、禁用菜品
     * 
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 更新菜品信息
     * 
     * @param dishDTO
     * @return
     */
    void updateWithFlavor(DishDTO dishDTO);

    /**
     * 根据id查询菜品
     * 
     * @param id
     * @return
     */
    DishVO getDishById(Long id);

    /**
     * 根据分类id查询菜品
     *
     * @param categoryId
     * @return
     */
    List<Dish> list(Long categoryId);

    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    List<DishVO> listWithFlavor(Dish dish);
}
