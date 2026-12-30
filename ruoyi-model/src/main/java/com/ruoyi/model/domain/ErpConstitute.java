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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 【请填写功能名称】对象 erp_constitute
 *
 * @author ruoyi
 * @date 2021-04-26
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_constitute")
@KeySequence(value = "seq_erp_constitute")
public class ErpConstitute implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 类型：0->组装；1->拆装
     */
    @Excel(name = "类型：0->组装；1->拆装")
    private Integer type;

    /**
     * 组合商品ID
     */
    @Excel(name = "组合商品ID")
    private Long combineId;

    /**
     * 組合數量
     */
    @Excel(name = "組合數量")
    private Long constituteQty;

    /**
     * 單位ID
     */
    @Excel(name = "單位ID")
    private Long uintId;

    /**
     * 操作時間
     */
    @Excel(name = "操作時間", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date constituteTime;

    /**
     * 操作人
     */
    @Excel(name = "操作人")
    private Long createOpt;

    /**
     * 单位成本
     */
    @Excel(name = "单位成本")
    private BigDecimal unitCost;

    /**
     * 审核状态
     */
    @Excel(name = "审核状态")
    private Integer status;

    private Long warehouseId;

    private Long warehouseSubId;


}
