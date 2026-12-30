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
 * 【请填写功能名称】对象 erp_stock_out_detail
 *
 * @author ruoyi
 * @date 2021-04-20
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_stock_out_detail")
@KeySequence(value = "seq_erp_stock_out_detail")
public class ErpStockOutDetail implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 出仓单id
     */
    @Excel(name = "出仓单id")
    private Long stockOutId;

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
     * 出仓数
     */
    @Excel(name = "出仓数")
    private Integer outQty;


    /**
     * 计量单位id
     */
    @Excel(name = "计量单位id")
    private Long unitId;
}
