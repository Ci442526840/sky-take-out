package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "员工列表查询返回的数据格式")
public class EmployeeListVO<T> implements Serializable {

    @ApiModelProperty("员工总数")
    private Long total;

    @ApiModelProperty("员工列表")
    private List<T> records;

    @ApiModelProperty("当前页数")
    private Integer page;

    @ApiModelProperty("页面大小")
    private Integer pageSize;

}
