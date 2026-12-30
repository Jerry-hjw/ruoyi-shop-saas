package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品仓库管理 父类
 *
 * @author haojun.wu
 * @date 2021-04-16
 */
@Data
public class ShopSuperWarehouse implements Serializable {

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 删除状态：0-&gt;未删除；1-&gt;已删除
     */
    @Excel(name = "删除状态：0-&gt;未删除；1-&gt;已删除")
    private Integer deleteStatus;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 商品ID
     */
    @Excel(name = "商品ID")
    private Long productId;

    /**
     * 运费类型 0： 包邮  1：买家承担运费
     */
    @Excel(name = "运费类型 0： 包邮  1：买家承担运费")
    private Integer transFee;

    /**
     * 运费模板ID
     */
    @Excel(name = "运费模板ID")
    private Long transportTemplateId;

    /**
     * 库存
     */
    @Excel(name = "库存")
    private Long stock;

    /**
     * 库存预警值
     */
    @Excel(name = "库存预警值")
    private Long lowStock;

    /**
     * 店铺价格
     */
    @Excel(name = "店铺价格")
    private BigDecimal price;

    /**
     * 零售价
     */
    @Excel(name = "零售价")
    private BigDecimal originalPrice;

    /**
     * 规格描述
     */
    @Excel(name = "规格描述")
    private String specDetail;

    /**
     * 上架状态
     */
    private Integer status;

    /**
     * 默认价格库存ID
     */
    private Long showPriceSkuId;

    /** 新品状态:0-&gt;不是新品；1-&gt;新品 */
    @Excel(name = "新品状态:0-&gt;不是新品；1-&gt;新品")
    private Integer newStatus;

    /** 推荐状态；0-&gt;不推荐；1-&gt;推荐 */
    @Excel(name = "推荐状态；0-&gt;不推荐；1-&gt;推荐")
    private Integer recommandStatus;

    /**
     * 销量
     */
    @Excel(name = "销量")
    private Long sale;

    /**
     * 税率模板ID
     */
    @Excel(name = "税率模板ID")
    private Long rateTemplateId;

    /** 初级加盟价格 */
    private BigDecimal agentPrice;

    /** 高级加盟价格 */
    private BigDecimal secAgentPrice;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPrice;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPrice;

    @TableField(exist = false)
    private BigDecimal totalProfitPrice;

    @TableField(exist = false)
    private BigDecimal totalProfitPriceBefore;

    @TableField(exist = false)
    private ShopProduct product;

    @TableField(exist = false)
    private ShopSkuStock skuStock;

    @TableField(exist = false)
    private BigDecimal unitCostPrice;

    @TableField(exist = false)
    private BigDecimal maxInPrice;

    @TableField(exist = false)
    private BigDecimal newInPrice;

    @TableField(exist = false)
    private BigDecimal enPrimeurPrice;


}
