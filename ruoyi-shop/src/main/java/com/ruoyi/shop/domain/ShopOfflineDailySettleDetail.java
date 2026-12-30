package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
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
 * 线下销售及到店付款日结详情对象 shop_offline_daily_settle_detail
 *
 * @author haojun.wu
 * @date 2022-01-20
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_offline_daily_settle_detail")
@KeySequence(value = "seq_shop_offline_daily_settle_detail")
public class ShopOfflineDailySettleDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 加盟商清算ID
     */
    @Excel(name = "加盟商清算ID")
    private Long offlineDailySettleId;

    /**
     * 订单编号
     */
    @Excel(name = "订单编号")
    private String orderSn;

    /**
     * 商品ID
     */
    @Excel(name = "商品ID")
    private Long productId;

    /**
     * 货号
     */
    @Excel(name = "货号")
    private String productSn;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    private String productName;

    /**
     * 销售数量
     */
    @Excel(name = "销售数量")
    private Long saleQuantity;

    /**
     * 商品单价
     */
    @Excel(name = "商品单价")
    private BigDecimal productPrice;

    /**
     * 会员等级折扣金额
     */
    @Excel(name = "会员等级折扣金额")
    private BigDecimal memberDiscountAmount;

    /**
     * 总金额
     */
    @Excel(name = "总金额")
    private BigDecimal totalAmount;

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
     * 会员账号
     */
    @Excel(name = "会员账号")
    private String memberUsername;

    /**
     * 交易时间
     */
    @Excel(name = "交易时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderCreateTime;

    private Integer sort;



}
