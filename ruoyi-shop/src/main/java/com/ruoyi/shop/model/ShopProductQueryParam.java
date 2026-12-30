package com.ruoyi.shop.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 产品查询参数
 * Created by macro on 2018/4/27.
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ShopProductQueryParam {

    private Integer publishStatus;

    private Integer verifyStatus;

    private String keyword;

    private String productSn;

    private Long productCategoryId;

    private Long brandId;

    private Integer warehouseType;

    private Integer productType;

    private Integer isRemovable;

    private Integer bondedStatus;

    private Integer domesticStatus;

    private Integer overseasStatus;

    private Integer warehouseStatusType;

    private Long id;

    private Integer pageNum;

    private Integer pageSize;

    private Integer specType;

    private String belongWarehouse;

    public ShopProductQueryParam() {
    }

    public ShopProductQueryParam(String keyword, Integer warehouseType,Integer productType) {
        this.keyword = keyword;
        this.warehouseType = warehouseType;
        this.productType = productType;
    }
}
