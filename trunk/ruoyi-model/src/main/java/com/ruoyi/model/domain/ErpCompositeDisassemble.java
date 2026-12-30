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
 * 复合商品拆装单对象 erp_composite_disassemble
 *
 * @author ruoyi
 * @date 2021-12-08
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_composite_disassemble")
@KeySequence(value = "seq_erp_composite_disassemble")
public class ErpCompositeDisassemble implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 复合商品ID
     */
    @Excel(name = "复合商品ID")
    private Long compositeProductId;

    /**
     * 單位ID
     */
    @Excel(name = "單位ID")
    private Long uintId;

    /**
     * 创建時間
     */
    @Excel(name = "创建時間", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 操作人ID
     */
    @Excel(name = "操作人ID")
    private Long operatorId;

    /**
     * 审核状态：【-1】已取消；【0】待审核；【1】审核通过；【2】已拒绝；【3】已完成
     */
    @Excel(name = "审核状态")
    private Integer status;

    /**
     * 仓库ID
     */
    @Excel(name = "仓库ID")
    private Long warehouseId;

    /**
     * 子仓库ID
     */
    @Excel(name = "子仓库ID")
    private Long warehouseSubId;

    /**
     * $column.columnComment
     */
    @Excel(name = "复合商品WarehouseProductId")
    private Long compositeWarehouseProductId;

    private String remark;

    private Long approvorId;

}
