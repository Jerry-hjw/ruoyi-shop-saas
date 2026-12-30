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
import java.util.Date;

/**
 * 商城运费规则对象 shop_transport_rule
 *
 * @author ruoyi
 * @date 2021-03-19
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_transport_rule")
@KeySequence(value = "seq_shop_transport_rule")
public class ShopTransportRule implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 模板ID */
    @Excel(name = "模板ID")
    private Long templateId;

    /** 起初运费的条件 */
    @Excel(name = "起初运费的条件")
    private BigDecimal firstPiece;

    /** 后续运费的条件 */
    @Excel(name = "后续运费的条件")
    private BigDecimal continuousPiece;

    /** 起初运费 */
    @Excel(name = "起初运费")
    private BigDecimal firstFee;

    /** 后续运费 */
    @Excel(name = "后续运费")
    private BigDecimal continuousFee;

    /** 开始金额 */
    @Excel(name = "开始金额")
    private BigDecimal minAmount;

    /** 结束金额（-1为不限） */
    @Excel(name = "结束金额" , readConverterExp = "-=1为不限")
    private BigDecimal maxAmount;

    /** 按金额方式的运费 */
    @Excel(name = "按金额方式的运费")
    private BigDecimal amountFee;

    /** 创建时间 */
    private Date createTime;
}
