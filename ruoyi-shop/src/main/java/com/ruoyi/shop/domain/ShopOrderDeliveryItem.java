package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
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

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_order_delivery_item")
@KeySequence(value = "seq_shop_order_delivery_item")
public class ShopOrderDeliveryItem implements Serializable {

    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 订单id */
    @Excel(name = "订单id")
    private Long orderId;

    /** 订单编号 */
    @Excel(name = "订单编号")
    private String orderSn;

    /** $column.columnComment */
    @Excel(name = "订单编号")
    private Long productId;

    /** $column.columnComment */
    @Excel(name = "订单编号")
    private String productPic;

    /** $column.columnComment */
    @Excel(name = "订单编号")
    private String productName;

    /** $column.columnComment */
    @Excel(name = "订单编号")
    private String productBrand;

    /** $column.columnComment */
    @Excel(name = "订单编号")
    private String productSn;

    /** 会员价 */
    @Excel(name = "会员价")
    private BigDecimal productPrice;

    /** 购买数量 */
    @Excel(name = "购买数量")
    private Long productQuantity;

    /** 购买数量 */
    @Excel(name = "待出仓数量")
    private Integer toOutQty;

    /** 购买数量 */
    @Excel(name = "已出仓数量")
    private Integer outQty;

    /** 商品sku编号 */
    @Excel(name = "商品sku编号")
    private Long productSkuId;

    /** 商品sku条码 */
    @Excel(name = "商品sku条码")
    private String productSkuCode;

    /** 商品分类id */
    @Excel(name = "商品分类id")
    private Long productCategoryId;

    /** 商品促销名称 */
    @Excel(name = "商品促销名称")
    private String promotionName;

    /** 商品促销分解金额 */
    @Excel(name = "商品促销分解金额")
    private BigDecimal promotionAmount;

    /** 优惠券优惠分解金额 */
    @Excel(name = "优惠券优惠分解金额")
    private BigDecimal couponAmount;

    /** 积分优惠分解金额 */
    @Excel(name = "积分优惠分解金额")
    private BigDecimal integrationAmount;

    /** 该商品经过优惠后的分解金额 */
    @Excel(name = "该商品经过优惠后的分解金额")
    private BigDecimal realAmount;

    /** $column.columnComment */
    @Excel(name = "该商品经过优惠后的分解金额")
    private Long giftIntegration;

    /** $column.columnComment */
    @Excel(name = "该商品经过优惠后的分解金额")
    private Long giftGrowth;

    /** 商品销售属性:[{"key":"颜色","value":"颜色"},{"key":"容量","value":"4G"}] */
//    @Excel(name = "商品销售属性:[{"key":"颜色","value":"颜色"},{"key":"容量","value":"4G"}]")
    private String productAttr;

    /** 仓库类型 */
    private Integer warehouseType;

    /** 商品仓库信息ID */
    private Long productWarehouseId;

    /** 精选活动商品ID */
    private Long activityProductId;

    /** 秒杀商品ID */
    private Long seckillProductId;

    /** 活动类型 0：普通商品；1：精选活动；2：秒杀商品*/
    private Integer activityType;

    /**
     * 单品：0，套装：1
     */
    private Integer productType;

    private BigDecimal tax;

    private BigDecimal tariff;

    private BigDecimal valueAddedTax;

    private BigDecimal exciseTax;

    private BigDecimal unitCost;

    /**发货单id*/
    private Long deliveryId;

    /** 单位id */
    private Long erpUnitId;
}
