package com.ruoyi.tx.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import com.ruoyi.common.annotation.Excel;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 卡bin对象 tx_upop_card_bin_info
 *
 * @author ruoyi
 * @date 2021-07-06
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("tx_upop_card_bin_info")
@KeySequence(value = "seq_tx_upop_card_bin_info")
public class TxUpopCardBinInfo implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private String id;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Date createTime;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private String deleteflag;

    /** 发卡行代码 */
    @Excel(name = "发卡行代码")
    private String issuerIin;

    /** 发卡行名称 */
    @Excel(name = "发卡行名称")
    private String issuerName;

    /** 发卡行中文名称 */
    @Excel(name = "发卡行中文名称")
    private String issuerNameCn;

    /** 卡等级 */
    @Excel(name = "卡等级")
    private String cardLevel;

    /** 发卡地区 */
    @Excel(name = "发卡地区")
    private String issuingRegion;

    /** $column.columnComment */
    @Excel(name = "发卡地区")
    private String cardProduct;

    /** $column.columnComment */
    @Excel(name = "发卡地区")
    private String reserved;

    /** 卡标识长度 */
    @Excel(name = "卡标识长度")
    private String binLength;

    /** 卡标识 */
    @Excel(name = "卡标识")
    private String bin;

    /** 账号长度 */
    @Excel(name = "账号长度")
    private String panLength;

    /** 卡种 */
    @Excel(name = "卡种")
    private String cardType;

    /** 单双信息 */
    @Excel(name = "单双信息")
    private String singleDualMessage;

    /** 扣账币种 */
    @Excel(name = "扣账币种")
    private String billingCurrency;

    /** 支持交易类型 */
    @Excel(name = "支持交易类型")
    private String transactionTypeSupported;

    /** 支持交易渠道 */
    @Excel(name = "支持交易渠道")
    private String transactionChannelSupported;

    /** 开通网络 */
    @Excel(name = "开通网络")
    private String networkOpended;

    /** 银行代码 */
    @Excel(name = "银行代码")
    private String bankCode;

    /** 更新时间 */
    private Date updateTime;
}
