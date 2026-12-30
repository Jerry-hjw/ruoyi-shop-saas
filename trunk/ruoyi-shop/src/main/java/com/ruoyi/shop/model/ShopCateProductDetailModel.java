package com.ruoyi.shop.model;

import lombok.Data;

import java.util.List;

/**
 * 商品视图Model
 *
 * @author haojun.wu
 */
@Data
public class ShopCateProductDetailModel {

    private Long id;

    private String cateName;

    private String icon;

    private String pcIcon;

    List<ShopProductDetailModel> shopProductDetailModelList;

}
