package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 发货对象 shop_order_delivery
 * 
 * @author ruoyi
 * @date 2021-04-06
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_order_delivery")
@KeySequence(value = "seq_shop_order_delivery")
public class ShopOrderDelivery implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 运单信息 */
    @Excel(name = "运单信息")
    private String waybillNumber;

    /** 发货流水号 */
    @Excel(name = "发货流水号")
    private String deliveryNo;

    /** 发货状态 */
    @Excel(name = "发货状态")
    private Integer deliveryStatus;

    /** 发货人id */
    @Excel(name = "发货人id")
    private Long userId;

    /** 订单id */
    @Excel(name = "订单id")
    private Long orderId;

    /** 终止发货操作人 */
    @Excel(name = "终止发货操作人")
    private String operator;

    /** 终止发货时间 */
    @Excel(name = "终止发货时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operatingTime;

    /** 退款单id */
    @Excel(name = "退款单id")
    private Long orderRefundId;

    @Excel(name = "仓库id")
    private Long warehouseId;

    @TableField(exist = false)
    private String deliveryCompany;

    @TableField(exist = false)
    private String deliverySerialNumber;

}
