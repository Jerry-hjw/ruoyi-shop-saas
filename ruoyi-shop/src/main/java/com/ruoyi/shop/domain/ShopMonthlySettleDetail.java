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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商城日结详情对象 shop_monthly_settle_detail
 *
 * @author haojun.wu
 * @date 2022-01-26
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_monthly_settle_detail")
@KeySequence(value = "seq_shop_monthly_settle_detail")
public class ShopMonthlySettleDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 商城月结清算ID
     */
    @Excel(name = "商城月结清算ID")
    private Long monthlySettleId;

    /**
     * 订单编号
     */
    @Excel(name = "订单编号")
    private String orderSn;

    /**
     * 订单来源
     */
    @Excel(name = "订单来源")
    private Integer sourceType;

    /**
     * 支付方式
     */
    @Excel(name = "支付方式")
    private Integer payType;

    /**
     * 订单状态（0待付款 1待发货 2已发货 3已收货 4已取消 5已完成 6已退款）
     */
    @Excel(name = "订单状态", readConverterExp = "0=待付款,1=待发货,2=已发货,3=已收货,4=已取消,5=已完成,6=已退款")
    private Integer orderStatus;

    /**
     * 商品总额
     */
    @Excel(name = "商品总额")
    private BigDecimal productPriceTotal;

    /**
     * 会员折扣汇率
     */
    @Excel(name = "会员折扣汇率")
    private BigDecimal memberDiscountRate;

    /**
     * 优惠券抵扣金额
     */
    @Excel(name = "优惠券抵扣金额")
    private BigDecimal couponAmount;

    /**
     * 积分抵扣金额
     */
    @Excel(name = "积分抵扣金额")
    private BigDecimal integrationAmount;

    /**
     * 应付金额（实际支付金额）
     */
    @Excel(name = "应付金额", readConverterExp = "实=际支付金额")
    private BigDecimal payAmount;

    /**
     * 退款金额
     */
    @Excel(name = "退款金额")
    private BigDecimal returnAmount;

    /**
     * 利润
     */
    @Excel(name = "利润")
    private BigDecimal profit;

    /**
     * 订单时间
     */
    @Excel(name = "订单时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderCreateTime;

    /**
     * 会员ID
     */
    @Excel(name = "会员ID")
    private Long memberId;

    /**
     * 会员手机号码
     */
    @Excel(name = "会员手机号码")
    private String memberPhone;


    /**
     * 是否为月结订单：0.否 1.是
     */
    @Excel(name = "月结" , readConverterExp = "0=否,1=是",sort = 5)
    private Integer isMonthly;

    /**
     * 会员账号
     */
    @Excel(name = "会员账号")
    private String memberUsername;

    @TableField(exist = false)
    private String orderCreateTimeStr;

    @TableField(exist = false)
    private String payTypeStr;

    @TableField(exist = false)
    private String sourceTypeStr;

    @TableField(exist = false)
    private String orderStatusStr;

}
