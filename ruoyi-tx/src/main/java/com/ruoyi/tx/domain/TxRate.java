package com.ruoyi.tx.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import com.ruoyi.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 货币汇率对象 tx_rate
 *
 * @author ruoyi
 * @date 2021-07-26
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("tx_rate")
@KeySequence(value = "seq_tx_rate")
public class TxRate implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 卖出货币id */
    @Excel(name = "卖出货币id")
    private Long sellCurrencyId;

    /** 买入货币id */
    @Excel(name = "买入货币id")
    private Long buyCurrencyId;

    /** 交换汇率 */
    @Excel(name = "交换汇率")
    private BigDecimal exchangeRate;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long auditBy;

    /** 创建时间 */
    @Excel(name = "创建时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 审核时间 */
    @Excel(name = "审核时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    /** 审核状态（0未审核 1审核通过 2审核不通过） */
    @Excel(name = "审核状态" , readConverterExp = "0=未审核,1=审核通过,2=审核不通过")
    private Integer auditStatus;

    @TableField(exist = false)
    private String sellCurrency;

    @TableField(exist = false)
    private String buyCurrency;
}
