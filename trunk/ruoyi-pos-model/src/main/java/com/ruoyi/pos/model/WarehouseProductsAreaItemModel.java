package com.ruoyi.pos.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class WarehouseProductsAreaItemModel {

    @ApiModelProperty(value = "区域id")
    private Long id;

    @ApiModelProperty(value = "主仓库id")
    private Long warehouseId;

    @ApiModelProperty(value = "子仓库id")
    private Long subWarehouseId;

    @ApiModelProperty(value = "区域名称")
    private String name;

    @ApiModelProperty(value = "父区域id")
    private Long parentId;

    @ApiModelProperty(value = "排序")
    private Long sort;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
