package com.ruoyi.model.domain;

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
 * 【请填写功能名称】对象 erp_constitute_detail
 *
 * @author ruoyi
 * @date 2021-04-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_constitute_detail")
@KeySequence(value = "seq_erp_constitute_detail")
public class ErpConstituteDetail implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 组装拆装单号
     */
    @Excel(name = "组装拆装单号")
    private Long constituteId;

    /**
     * 商品ID
     */
    @Excel(name = "商品ID")
    private Long productId;

    /**
     * 规格ID
     */
    @Excel(name = "规格ID")
    private Long modelNo;

    /**
     * 總數量
     */
    @Excel(name = "總數量")
    private Long totalQty;

    /**
     * 單位數量
     */
    @Excel(name = "單位數量")
    private Long unitQty;

    /**
     * 單位ID
     */
    @Excel(name = "單位ID")
    private Long unitId;

    /**
     * 是否够库存：0->不够；1->够
     */
    @Excel(name = "是否够库存：0->不够；1->够")
    private Integer isEnough;

    /**
     * $column.columnComment
     */
    @Excel(name = "是否够库存：0->不够；1->够")
    private BigDecimal unitCost;

    /**
     * $column.columnComment
     */
    @Excel(name = "是否够库存：0->不够；1->够")
    private Long stockQty;
}
