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

/**
 * 加盟商返利对象 shop_alliance_rebate
 *
 * @author ruoyi
 * @date 2021-12-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_alliance_rebate")
@KeySequence(value = "seq_shop_alliance_rebate")
public class ShopAllianceRebate implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 单月销售金额【从】
     */
    @Excel(name = "单月销售金额【从】")
    private BigDecimal saleAmountFrom;

    /**
     * 单月销售金额【到】
     */
    @Excel(name = "单月销售金额【到】")
    private BigDecimal saleAmountTo;

    /**
     * 分润比例【基本】
     */
    @Excel(name = "分润比例【基本】")
    private BigDecimal baseProfitPercent;

    /**
     * 分润比例【超级】
     */
    @Excel(name = "分润比例【超级】")
    private BigDecimal superProfitPercent;

    private Integer rank;

}
