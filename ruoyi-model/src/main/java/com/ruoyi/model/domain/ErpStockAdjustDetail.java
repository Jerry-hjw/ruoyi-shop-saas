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

/**
 * 调节单详情对象 erp_stock_adjust_detail
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_adjust_detail")
@KeySequence(value = "seq_erp_stock_adjust_detail")
public class ErpStockAdjustDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 调节单id
     */
    @Excel(name = "调节单id")
    private Long stockAdjustId;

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
     * 调节数（单品）
     */
    @Excel(name = "调节数")
    private Integer adjustNumber;

    /**
     * 调节数（冻结）
     */
    private Integer lockAdjustNumber;

    /**
     * 调节数（套装）
     */
    private Integer constituteAdjustNumber;

    /**
     * 计量单位id
     */
    @Excel(name = "计量单位id")
    private Long unitId;

}
