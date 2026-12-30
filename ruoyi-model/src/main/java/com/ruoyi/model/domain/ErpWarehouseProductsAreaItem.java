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
 * 【仓库区域】对象 erp_warehouse_products_area_item
 *
 * @author ruoyi
 * @date 2022-01-18
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_warehouse_products_area_item")
@KeySequence(value = "seq_erp_warehouse_products_area_item")
public class ErpWarehouseProductsAreaItem implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 主仓库id
     */
    @Excel(name = "主仓库id")
    private Long warehouseId;

    /**
     * 子仓库id
     */
    @Excel(name = "子仓库id")
    private Long subWarehouseId;

    /**
     * 区域名称
     */
    @Excel(name = "区域名称")
    private String name;

    /**
     * 父区域id
     */
    @Excel(name = "父区域id")
    private Long parentId;

    /**
     * 排序
     */
    @Excel(name = "排序")
    private Long sort;

    /**
     * 添加时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
