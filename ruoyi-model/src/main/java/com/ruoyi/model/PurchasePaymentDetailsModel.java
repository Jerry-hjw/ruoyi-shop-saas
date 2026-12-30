package com.ruoyi.model;

import com.ruoyi.model.domain.ErpPurchasePaymentPlan;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @description: 采购单付款计划详细
 * @author: genlin.Li
 * @create: 2023-02-28 11:43
 **/
@Data
public class PurchasePaymentDetailsModel implements Serializable {

    /**
     * 采购单编号
     */
    private Long purchaseOrderId;

    private Integer orderType;

    /**
     * 交易币种
     */
    private String currency;

    /**
     * 总交易金额
     */
    private BigDecimal totalAmount;

    /**
     * 已计划付款金额
     */
    private BigDecimal paymentAmountPlan;

    /**
     * 未计划付款金额
     */
    private BigDecimal unPaymentAmountPlan;

    private String purchasePaymentPlanListStr;

    private List<ErpPurchasePaymentPlanModel> planList;



}
