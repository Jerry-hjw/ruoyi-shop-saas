package com.ruoyi.model;

import lombok.Data;

@Data
public class ProductCombinModel {

    private Integer warehouseType;//仓库类型

    private Long productId;//组合商品id

    private String productName;//组合商品名称

    private Integer erpUnitId;//组合套装单位id

    private String unitName;//组合单位名称

    private Integer stock;//组合商品数量

    private String pic;//商品图片

    private String combinOriginalPrice;//组合商品原价

}
