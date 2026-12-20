package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;

public interface EmployeeService {

    /**
     * 员工登录
     * 
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);

    /**
     * 员工注册
     * 
     * @param employeeDTO
     */
    void register(EmployeeDTO employeeDTO);

    /**
     * 员工分页查询（PageHelper）
     *
     * @param employeePageQueryDTO 分页查询参数
     * @return 分页结果
     */
    PageResult<Employee> queryByPage(EmployeePageQueryDTO employeePageQueryDTO);

    /**
     * 更新员工状态
     * 
     * @param id
     * @param status
     */
    void startOrStop(Long id, Integer status);


    /**
     * 通过id查询员工
     * 
     * @param id
     * @return
     */
    Employee getEmpById(Long id);


    /**
     * 更新员工
     * 
     * @param employeeDTO
     */
    void updateInfo(EmployeeDTO employeeDTO);
}
