package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 采购支付计划对象 erp_purchase_payment_plan
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_purchase_payment_plan")
@KeySequence(value = "seq_erp_purchase_payment_plan")
public class ErpPurchasePaymentPlan implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键id
     */
    @TableId(value = "id")
    @Excel(name = "计划编号",sort = 10)
    private Long id;

    /**
     * 采购单id
     */
    @Excel(name = "采购单",sort = 0)
    private Long purchaseOrderId;

    /**
     * 采购单类型  0普遍，1内部
     */
    @Excel(name = "采购单类型",sort = 1,readConverterExp = "0=普通采购单,1=内部采购单")
    private Integer orderType;

    /**
     * 计划付款金额（采购单采购的币种金额）
     */
    @Excel(name = "计划付款金额",sort = 60)
    private BigDecimal payAmount;

    /**
     * 计划付款日期
     */
    @Excel(name = "计划付款日期", width = 30, dateFormat = "yyyy-MM-dd",sort = 30)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date planPayDate;

    /**
     * 状态，0待付款，1申请中，2付款中，3已付款
     */
    //@Excel(name = "状态，0待付款，1申请中，2付款中，3已付款")
    private Integer status;

    /**
     * 备注
     */
    //@Excel(name = "备注")
    private String remark;

    /**
     * 申请付款金额
     */
    @Excel(name = "已申请付款金额",sort = 70)
    private BigDecimal applyAmount;

    /**
     * 已付款金额
     */
    @Excel(name = "已付款金额",sort = 80)
    private BigDecimal payedAmount;

    /*   */
    /**
     * 基于HKD的汇率
     */
    //@Excel(name = "基于HKD的汇率")
    private BigDecimal exchangeHkd;

    /**
     * 港币付款金额
     */
    //@Excel(name = "港币付款金额")
    private BigDecimal amountHkd;

    /**
     * 0:不存在被使用的 ， 1 被使用中
     */
    @TableField(exist = false)
    private Integer ifExists = 0;

    /**
     * 0:正常 ，1 删除
     */
    @TableField(exist = false)
    private Integer delFlag = 0;


}
