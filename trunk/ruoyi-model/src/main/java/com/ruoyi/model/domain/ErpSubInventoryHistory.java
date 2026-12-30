package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 【请填写功能名称】对象 erp_sub_inventory_history
 *
 * @author ruoyi
 * @date 2022-06-27
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_sub_inventory_history")
@KeySequence(value = "seq_erp_sub_inventory_history")
public class ErpSubInventoryHistory implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @Excel(name = "编号", sort = 1)
    private Long id;

    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 子仓库ID
     */
    private Long warehouseSubId;

    /**
     * 商品id
     */
    @Excel(name = "商品编号", sort = 66)
    private Long productId;

    /**
     * 规格id
     */
    private Long skuStockId;

    /**
     * 原始单类型（进仓单/出仓单类型）
     */
    //@Excel(name = "原始单类型" ,sort = 70,readConverterExp = "进=仓单/出仓单类型")
    @Excel(name = "原始单类型", dictType = "erp_form_type", sort = 70)
    private Integer sourceType;

    /**
     * 原始单id（进仓单/出仓单id）
     */
    //@Excel(name = "原始单id" ,sort = 71, readConverterExp = "进=仓单/出仓单id")
    @Excel(name = "原始单编号", sort = 75)
    private Long sourceId;

    /**
     * 变动前数量
     */
    @Excel(name = "变动前数量", sort = 26)
    private Integer beforeQuantity;

    /**
     * 变动数量
     */
    @Excel(name = "变动数量", sort = 27)
    private Integer changeQuantity;

    /**
     * 变动后数量
     */
    @Excel(name = "变动后数量", sort = 28)
    private Integer afterQuantity;

    /**
     * 单位id
     */
    private Long unitId;

    /**
     * 备注
     */
    private String remark;

    /** $column.columnComment */

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 80)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 变动前数量（冻结）
     */
    @Excel(name = "变动前数量（冻结）", sort = 29)
    private Integer lockBeforeQuantity;

    /**
     * 变动数量（冻结）
     */
    @Excel(name = "变动数量（冻结）", sort = 30)
    private Integer lockChangeQuantity;

    /**
     * 变动后数量（冻结）
     */
    @Excel(name = "变动后数量（冻结）", sort = 31)
    private Integer lockAfterQuantity;

    /**
     * 商品类型 0：单品 1：套装
     */
    //@Excel(name = "商品类型 0：单品 1：套装")
    private Integer productType;

    /**
     * 变动前数量（套装）
     */
    @Excel(name = "变动前数量（套装）", sort = 32)
    private Integer constituteBeforeQuantity;

    /**
     * 变动数量（套装）
     */
    @Excel(name = "变动数量（套装）", sort = 33)
    private Integer constituteChangeQuantity;

    /**
     * 变动后数量（套装）
     */
    @Excel(name = "变动后数量（套装）", sort = 34)
    private Integer constituteAfterQuantity;
}
