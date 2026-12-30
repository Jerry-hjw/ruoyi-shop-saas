package com.ruoyi.shop.model;

import lombok.Data;

import java.util.Date;

@Data
public class CombinProductWpRfidModel {

    /**
     * 仓库商品ID
     */
    private Long id;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 组装或拆装时间
     */
    private Date assemblyOrDisassemblyTime;

    /**
     * 入仓时间
     */
    private Date stockInTime;


}
