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
 * 退货商品对象 shop_portion_return_product
 *
 * @author ruoyi
 * @date 2021-04-07
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_portion_return_product")
@KeySequence(value = "seq_shop_portion_return_product")
public class ShopPortionReturnProduct implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 订单id */
    @Excel(name = "订单id")
    private Long orderId;

    /** 退货申请id */
    @Excel(name = "退货申请id")
    private Long returnApplyId;

    /** 退货商品id */
    @Excel(name = "退货商品id")
    private Long productId;

    /** 商品图片 */
    @Excel(name = "商品图片")
    private String productPic;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 商品品牌 */
    @Excel(name = "商品品牌")
    private String productBrand;

    /** 商品销售属性：颜色：红色；尺码：xl; */
    @Excel(name = "商品销售属性：颜色：红色；尺码：xl;")
    private String productAttr;

    /** 退货数量 */
    @Excel(name = "退货数量")
    private Long productCount;

    /** 商品单价 */
    @Excel(name = "商品单价")
    private BigDecimal productPrice;

    /** 商品实际支付单价 */
    @Excel(name = "商品实际支付单价")
    private BigDecimal productRealPrice;

    /** 创建时间 */
    private Date createTime;

    /** 订单商品id */
    private Long shopItemId;

    /**
     * 优惠券抵扣（按比例）
     */
    private BigDecimal couponAmount;

    @TableField(exist = false)
    private Long productSkuId;

    @TableField(exist = false)
    private Long erpUnitId;

    @TableField(exist = false)
    private BigDecimal unitCost;

    @TableField(exist = false)
    private Integer buyCount;

    /**
     * shop_order_item.product_delivery_qty
     */
    @TableField(exist = false)
    private Integer productDeliveryQty;

    /**
     * 退供应商进货价
     */
//    private BigDecimal returnSupplierInPrice;

}
