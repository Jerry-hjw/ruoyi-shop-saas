package com.ruoyi.model.domain;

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
 * 【请填写功能名称】对象 shop_take_delivery_item
 *
 * @author ruoyi
 * @date 2021-05-29
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_take_delivery_item")
@KeySequence(value = "seq_shop_take_delivery_item")
public class ErpTakeDeliveryItem implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 提货记录id
     */
    @Excel(name = "提货记录id")
    private Long pickUpId;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    private String productName;

    /**
     * 商品规格
     */
    @Excel(name = "商品规格id")
    private Long productSkuId;

    /**
     * 商品规格
     */
    @Excel(name = "商品规格")
    private String productAttr;

    /**
     * 商品价格
     */
    @Excel(name = "商品价格")
    private BigDecimal productAmount;

    /**
     * 商品原有数量
     */
    @Excel(name = "商品原有数量")
    private Integer count;

    /**
     * 商品图片
     */
    @Excel(name = "商品图片")
    private String productPic;

    /**
     * 商品提取数量
     */
    @Excel(name = "商品提取数量")
    private Integer takeCount;

    /**
     * 订单id
     */
    @Excel(name = "订单id")
    private Long orderId;

    @Excel(name = "订单商品id")
    private Long orderItemId;

    @TableField(exist = false)
    private Integer totalCount;

    private Integer status;
    /**
     * 0 - 未出仓， 1 - 已出仓
     */
    private Integer stockOutStatus;

    //出仓数量
    private Long outQty;

    /*@TableField(exist = false)
    private Long productSkuId;*/

    @TableField(exist = false)
    private Integer stockQty;

    @TableField(exist = false)
    private Integer lockQty;

    @TableField(exist = false)
    private BigDecimal unitCost;

    @TableField(exist = false)
    private Long erpUnitId;

    @TableField(exist = false)
    private String productSn;

    @TableField(exist = false)
    private Integer activityType;

}
