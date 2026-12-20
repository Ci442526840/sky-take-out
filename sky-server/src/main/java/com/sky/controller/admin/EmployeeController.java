package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Api(tags = "员工管理")
@Slf4j
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    @ApiOperation(value = "员工登录", notes = "员工登录")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        // 登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * 退出
     *
     * @return
     */
    @PostMapping("/logout")
    @ApiOperation(value = "员工退出", notes = "员工退出")
    public Result<String> logout() {
        return Result.success();
    }

    /**
     * 添加员工
     * 
     * @param employeeDTO
     * @return
     */
    @PostMapping("")
    @ApiOperation(value = "添加员工", notes = "添加员工")
    public Result<String> addEmployee(@RequestBody EmployeeDTO employeeDTO) {
        log.info("新增员工：{}", employeeDTO);
        employeeService.register(employeeDTO);
        return Result.success();
    }

    /**
     * 员工分页查询
     * 
     * @param employeePageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "员工分页查询", notes = "员工分页查询")
    public Result<PageResult<Employee>> queryEmployee(EmployeePageQueryDTO employeePageQueryDTO) {
        log.info("查询员工：{}", employeePageQueryDTO);
        PageResult<Employee> pageResult = employeeService.queryByPage(employeePageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 启用/禁用员工
     * 
     * @param id
     * @param status
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation(value = "启用/禁用员工", notes = "启用/禁用员工")
    public Result<String> startOrStop(@PathVariable Integer status, Long id) {
        log.info("启用/禁用员工：{},{}", id, status);
        employeeService.startOrStop(id, status);
        return Result.success();
    }

    /**
     * 通过id查询员工
     * 
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "通过id查询员工", notes = "通过id查询员工")
    public Result<Employee> getEmpById(@PathVariable Long id) {
        log.info("员工：{}", id);
        Employee employee = employeeService.getEmpById(id);
        employee.setPassword(null);
        return Result.success(employee);
    }

    /**
     * 通过id修改员工信息
     * 
     * @param employeeDTO
     * @return
     */
    @PutMapping()
    @ApiOperation(value = "通过id修改员工信息", notes = "通过id修改员工信息")
    public Result<String> updateInfo(@RequestBody EmployeeDTO employeeDTO) {
        log.info("员工信息：{}", employeeDTO);
        employeeService.updateInfo(employeeDTO);
        return Result.success();
    }
}