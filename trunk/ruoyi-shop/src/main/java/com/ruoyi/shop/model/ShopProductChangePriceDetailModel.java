package com.ruoyi.shop.model;

import lombok.Data;

import java.util.List;

@Data
public class ShopProductChangePriceDetailModel {

    private Long id;

    private Integer status;

    private String title;

    private String remark;

    private Integer warehouseType;

    /**
     * 0；自动调价 1；审批调价
     */
    private Integer changePriceType;

    List<ShopProductChangePriceModel> detailList;
}
