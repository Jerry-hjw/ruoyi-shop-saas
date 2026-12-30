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
 * shop_change_exchange_detail对象 shop_change_exchange_detail
 *
 * @author ruoyi
 * @date 2023-09-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_change_exchange_detail")
@KeySequence(value = "seq_shop_change_exchange_detail")
public class ShopChangeExchangeDetail implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 汇率变动单id */
    @Excel(name = "汇率变动单id")
    private Long changeExchangeId;

    /** 目标币种 */
    @Excel(name = "目标币种")
    private String targetCurrency;

    /** 平台币种 */
    @Excel(name = "平台币种")
    private String sourceCurrency;

    /** 汇率 */
    @Excel(name = "汇率")
    private BigDecimal exchangeRate;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /**
     * 当前汇率
     */
    @TableField(exist = false)
    private BigDecimal exchangeRateCurren;
}
