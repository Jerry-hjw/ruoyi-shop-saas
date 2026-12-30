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

/**
 * 订单中所包含的商品对象 shop_order_item
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_order_item")
@KeySequence(value = "seq_shop_order_item")
public class ShopOrderItem implements Serializable {

private static final long serialVersionUID=1L;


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
    @Excel(name = "商品名称")
    private String productName;

    /** $column.columnComment */
    @Excel(name = "订单编号")
    private String productBrand;

    /** $column.columnComment */
    @Excel(name = "订单编号")
    private String productSn;

    /** 购买价 */
    @Excel(name = "购买价格")
    private BigDecimal productPrice;

    /** 会员价 */
    @Excel(name = "会员价格")
    private BigDecimal memberPrice;

    /** 购买数量 */
    @Excel(name = "购买数量")
    private Long productQuantity;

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
    @Excel(name = "会员等级抵扣金额")
    private BigDecimal promotionAmount;

    /** 优惠券优惠分解金额 */
    @Excel(name = "优惠券优惠分解金额")
    private BigDecimal couponAmount;

    /** 积分优惠分解金额 */
    @Excel(name = "积分优惠分解金额")
    private BigDecimal integrationAmount;

    /** 该商品经过优惠后的分解金额 */
    @Excel(name = "该商品经过优惠后的分解金额(除运费外的实付金额)")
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

    private Integer productDeliveryQty;

    private Integer productReturnQty;

    /** 单位id */
    private Long erpUnitId;

    @TableField(exist = false)
    private Integer billType;

    @TableField(exist = false)
    private BigDecimal lockQty;

    @TableField(exist = false)
    private boolean isSelect;

    public Integer getSubCount() {
       return subCount==null?0:subCount;
    }

    public void setSubCount(Integer subCount) {
        this.subCount = subCount;
    }

    /** 代取数量 */
    @TableField(exist = false)
    private Integer subCount;

    @TableField(exist = false)
    private Long portionReturnProductId;

    @Excel(name = "仓库id")
    private Long warehouseId;

    /** 运费金额 */
//    @Excel(name = "运费金额")
    private BigDecimal freightAmount;

    /**
     * 供应商进货价
     */
//    private BigDecimal supplierInPrice;


    /**
     * 分销商可得分润（所有商品）
     */
    private BigDecimal distributorProfit;

    /**
     * 分销商已退分润
     */
    private BigDecimal returnDistributorProfit;

    /**
     * 二级分销商可得分润（所有商品）
     */
    private BigDecimal secondDistributorProfit;

    /**
     * 二级分销商已退分润
     */
    private BigDecimal returnSecondDistributorProfit;

    /**
     * 对应等级的加盟价
     */
    private BigDecimal franchiseePrice;

    /**
     * 库存表中的可用库存
     */
    @TableField(exist = false)
    private Integer stockQuantity;

    /**
     * 发货单中的商品数量
     * shop_order_delivery_item.product_quantity
     */
    @TableField(exist = false)
    private Integer deliveryProductQuantity;
    /**
     * 发货单的待出仓数量
     */
    @TableField(exist = false)
    private Integer toOutQty;
    /**
     * 发货单的已出仓数量
     */
    @TableField(exist = false)
    private Integer outQty;
}
