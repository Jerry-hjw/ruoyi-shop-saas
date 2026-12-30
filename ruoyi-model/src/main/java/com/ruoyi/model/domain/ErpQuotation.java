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
 * @author ligenlin
 * @create 2022-05:14-12:51
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_quotation")
@KeySequence(value = "seq_erp_quotation")
public class ErpQuotation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id")
    private Long id;


    /**
     * 供应商id
     */
    @Excel(name = "供应商id")
    private Long supplierId;

    /**
     * 报价币种
     */
    @Excel(name = "报价币种")
    private String currency;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String remark;

    /**
     * 附件
     */
    @Excel(name = "附件")
    private String accessory;

    /**
     * 拒绝理由
     */
    private String rejectReason;


    /**
     * 换算汇率
     */
    @Excel(name = "换算汇率")
    private BigDecimal rate;


    /**
     * 创建人
     */
    @Excel(name = "创建人", readConverterExp = "s=ys_user")
    private Long creator;


    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;


    /**
     * 创建人
     */
    @Excel(name = "审批人", readConverterExp = "s=ys_user")
    private Long approver;


    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;


    /**
     * 仓库类型
     */
    @Excel(name = "仓库类型")
    private String warehouseType;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 报价月份
     */
    private String quotationMonth;

    /**
     * 有效天数
     */
    private Integer days;


}
