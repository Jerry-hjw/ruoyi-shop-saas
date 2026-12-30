package com.ruoyi.shop.model;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.domain.ShopDistributorPromotion;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DistributorPromotionModel  extends ShopDistributorPromotion {

    @Excel(name = "商品名称")
    private String productName;

    private String productSn;

    private BigDecimal productPrice;

    private int deleteFlag=2;

}
