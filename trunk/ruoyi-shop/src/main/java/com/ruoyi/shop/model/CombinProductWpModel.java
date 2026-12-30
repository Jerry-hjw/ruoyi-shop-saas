package com.ruoyi.shop.model;

import lombok.Data;

import java.util.List;

@Data
public class CombinProductWpModel {

    /**
     *  商品id
     */
    private Long id;

    /**
     * 仓库商品列表
     */
    private List<CombinProductWpRfidModel> combinProductWpRfidModelList;

}
