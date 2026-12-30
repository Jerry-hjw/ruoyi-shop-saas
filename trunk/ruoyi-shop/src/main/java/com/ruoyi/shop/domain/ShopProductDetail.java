package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopProductDetail {

    private Long id;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer warehouseType;

    private Integer lowStock;

    private Integer status;

    private Long productId;

    @TableField(exist = false)
    private String productPic;

    private Integer sale;

    private BigDecimal agentPrice;

    private BigDecimal secAgentPrice;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPrice;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPrice;

    private Integer stock;

    private Integer saleStock;

    @TableField(exist = false)
    private Integer isCollection;

    private Integer isRemovable;

    private Integer deleteStatus;

    @TableField(exist = false)
    private String productName;


}
