package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * 库存历史（流水）对象 erp_inventory_history
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_inventory_history")
@KeySequence(value = "seq_erp_inventory_history")
public class ErpInventoryHistory implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    @Excel(name = "编号", sort = 1)
    private Long id;

    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 商品id
     */
    @Excel(name = "商品编号", sort = 65)
    private Long productId;

    /**
     * 规格id
     */
    private Long skuStockId;

    /**
     * 原始单类型（进仓单/出仓单类型）
     */
    @Excel(name = "原始单类型", dictType = "erp_form_type", sort = 70)
    private Integer sourceType;

    /**
     * 原始单id（进仓单/出仓单id）
     */
    @Excel(name = "原始单编号", sort = 75)
    private Long sourceId;

    /**
     * 变动前数量
     */
    @Excel(name = "变动前数量", sort = 35)
    private Integer beforeQuantity;

    /**
     * 变动数量
     */
    //  @Excel(name = "变动数量", sort=9)
    private Integer changeQuantity;

    /**
     * 变动后数量
     */
    @Excel(name = "变动后数量", sort = 45)
    private Integer afterQuantity;

    /**
     * 单位id
     */
    private Long unitId;

    /**
     * 备注
     */
    //@Excel(name = "备注", sort = 85)
    private String remark;

    /**
     * 冻结前的数量
     */
    @Excel(name = "变动前数量（冻结）", sort = 50)
    private Integer lockBeforeQuantity;

    /**
     * 冻结变动数量
     */
//    @Excel(name = "冻结变动数量", sort=12)
    private Integer lockChangeQuantity;

    /**
     * 冻结变动后的数量
     */
    @Excel(name = "变动后数量（冻结）", sort = 60)
    private Integer lockAfterQuantity;

    @Excel(name = "变动前数量（套装）", sort = 61)
    private Integer constituteBeforeQuantity;

    @Excel(name = "变动数量（套装）", sort = 62)
    private Integer constituteChangeQuantity;

    @Excel(name = "变动后数量（套装）", sort = 63)
    private Integer constituteAfterQuantity;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 80)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
