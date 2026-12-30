package com.ruoyi.model;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;

@Data
public class ProductCountBySubWarehouseModel implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 仓库
     */
    @Excel(name = "仓库")
    private String warehouse;

    /**
     * 子仓库名称
     */
    @Excel(name = "子仓库")
    private String warehouseSubName;

    /**
     * 子仓库id
     */
    private Long warehouseSubId;

    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 数量
     */
    private Integer count;

}
