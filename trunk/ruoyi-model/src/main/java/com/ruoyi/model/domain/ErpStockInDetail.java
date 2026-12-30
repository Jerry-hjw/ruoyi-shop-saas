package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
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
 * 入库对象 erp_stock_in_detail
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_in_detail")
@KeySequence(value = "seq_erp_stock_in_detail")
public class ErpStockInDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @Excel(name = "明细记录ID")
    private Long id;

    /**
     * 进仓单id
     */
    @Excel(name = "进仓单id")
    private Long stockInId;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    /**
     * 规格id
     */
    @Excel(name = "规格id")
    private Long skuStockId;

    /**
     * 进仓数
     */
    @Excel(name = "进仓数")
    private Integer inNumber;

    /**
     * 单价
     */
    @Excel(name = "单价")
    private BigDecimal price;

    /**
     * 计量单位id
     */
    @Excel(name = "计量单位id")
    private Long unitId;

    /**
     * 进仓成本价（内部销售才需要填）
     */
    private BigDecimal inCostPrice;

}
