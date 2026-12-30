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
 * 【请填写功能名称】对象 erp_warehouse_area_interm
 *
 * @author ruoyi
 * @date 2021-06-02
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_warehouse_area_interm")
@KeySequence(value = "seq_erp_warehouse_area_interm")
public class ErpWarehouseAreaInterm implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 仓库id
     */
    @Excel(name = "仓库id")
    private Long warehouseId;

    /**
     * 提货地区id
     */
    @Excel(name = "提货地区id")
    private Long takeAreaId;

    /**
     * 是否是主仓库
     */
    @Excel(name = "是否是主仓库")
    private Integer isMainWarehouse;
}
