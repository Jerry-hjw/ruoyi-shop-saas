package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * sku的库存对象 shop_sku_stock
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_sku_stock")
@KeySequence(value = "seq_shop_sku_stock")
public class ShopSkuStock implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** sku编码 */
    @Excel(name = "sku编码")
    private String skuCode;

    /** 价格 */
    @Excel(name = "价格")
    private BigDecimal price;

    /** 库存 */
    @Excel(name = "库存")
    private Long stock;

    /** 预警库存 */
    @Excel(name = "预警库存")
    private Long lowStock;

    /** 展示图片 */
    @Excel(name = "展示图片")
    private String pic;

    /** 销量 */
    @Excel(name = "销量")
    private Long sale;

    /** 单品促销价格 */
    @Excel(name = "单品促销价格")
    private BigDecimal promotionPrice;

    /** 锁定库存 */
    @Excel(name = "锁定库存")
    private Long lockStock;

    /** 商品销售属性，json格式 */
    @Excel(name = "商品销售属性，json格式")
    private String spData;

    /** 创建时间 */
    private Date createTime;

    /** 进货价 */
    private BigDecimal costPrice;

    /** 商品仓库ID */
    private Long productWarehouseId;

    /** 仓库类型 */
    private Integer warehouseType;

    /** 上架状态 0：下架；1：上架 */
    private Integer status;

    /** 一级代理商价格 */
    private BigDecimal agentPrice;

    /** 二级代理商价格 */
    private BigDecimal secAgentPrice;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPrice;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPrice;

    /**
     * 期酒价
     */
    private BigDecimal enPrimeurPrice;

    /**
     * 根据 spData 解析后的字符串
     * [{"key":"颜色","value":"金色"},{"key":"容量","value":"16G"}] =》 颜色：金色，容量：16G
     */
    @TableField(exist = false)
    private String spec;

    @TableField(exist = false)
    private Integer count;

    @TableField(exist = false)
    private Integer limitCount;

    @TableField(exist = false)
    private Integer surplusStock;

    @TableField(exist = false)
    private Integer sort;

    @TableField(exist = false)
    private BigDecimal currentPrice;

    @TableField(exist = false)
    private String showPriceSkuStatus;

    @TableField(exist = false)
    private Integer stockQuantity;

    @TableField(exist = false)
    private Integer wType;
    @TableField(exist = false)
    private BigDecimal priceOld;
    @TableField(exist = false)
    private BigDecimal agentPriceOld;
    @TableField(exist = false)
    private BigDecimal secAgentPriceOld;
    @TableField(exist = false)
    /** 区域加盟价格 */
    private BigDecimal regionalAgentPriceOld;
    @TableField(exist = false)
    /** 省级加盟价格 */
    private BigDecimal provincialAgentPriceOld;

    @TableField(exist = false)
    private BigDecimal unitCostPrice;

    @TableField(exist = false)
    private BigDecimal maxInPrice;

}
