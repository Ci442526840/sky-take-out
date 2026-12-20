package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.result.PageResult;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        // 1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        // 2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            // 账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 密码比对
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            // 密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            // 账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        // 3、返回实体对象
        return employee;
    }

    /**
     * 员工注册
     * 
     * @param employeeDTO
     * @return
     */

    public void register(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        // 对象属性拷贝 把employeeDTO的属性拷贝到employee中
        BeanUtils.copyProperties(employeeDTO, employee);
        // 账号状态
        employee.setStatus(StatusConstant.ENABLE);
        // 账号密码
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));
        // 插入数据
        employeeMapper.insert(employee);
    }

    /**
     * 员工分页查询
     *
     * @param employeePageQueryDTO 分页查询参数
     * @return 分页结果
     */
    public PageResult<Employee> queryByPage(EmployeePageQueryDTO employeePageQueryDTO) {
        // 开启分页，PageHelper 会自动完成总记录数统计和 limit 拼接
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        Page<Employee> employeeList = employeeMapper.queryByPage(employeePageQueryDTO);
        return new PageResult<Employee>(employeeList.getTotal(), employeeList.getResult());
    }

    /**
     * 更新员工状态
     * 
     * @param id
     * @param status
     */
    public void startOrStop(Long id, Integer status) {
        // 创建实体类
        Employee employee = Employee.builder()
                .id(id)
                .status(status)
                .build();
        // 传入实体类，用xml语句实现动态更新参数
        employeeMapper.update(employee);
    };

    /**
     * 通过id查询员工
     * 
     * @param id
     * @return
     */
    public Employee getEmpById(Long id) {
        Employee employee = employeeMapper.getEmpById(id);
        return employee;
    };

    /**
     * 更新员工信息
     * 
     * @param employeeDTO
     * @return
     */
    public void updateInfo(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        employeeMapper.update(employee);
    }
}