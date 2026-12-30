package com.ruoyi.erp.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpPurchasePaymentPlan;
import com.ruoyi.model.ErpPurchasePaymentPlanModel;
import com.ruoyi.model.PurchasePaymentDetailsModel;

import java.math.BigDecimal;
import java.util.List;

/**
 * 采购支付计划Service接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface IErpPurchasePaymentPlanService extends IService<ErpPurchasePaymentPlan> {

    boolean saveOrUpdatePlan(PurchasePaymentDetailsModel model);

    List<ErpPurchasePaymentPlanModel> getPurchasePlanList(ErpPurchasePaymentPlanModel queryForm);

    ErpPurchasePaymentPlanModel getDetailById(Long purchaseId, Integer orderType);

    PurchasePaymentDetailsModel getPurchasePaymentDetailsById(Long id, Integer type);

    void applyPayAmount(Long id, BigDecimal payAmount);
    void cancelPayAmount(Long id, BigDecimal payAmount);
    void payAmountFinish(Long id, String Currency, BigDecimal payAmount,BigDecimal exchangeRate_HKD,BigDecimal Amount_HKD);
    List<ErpPurchasePaymentPlan> getListByPurchaseID(Long purchaseID, Integer orderType);
    void resetPaymentPlan(Long purchaseID, Integer orderType);
}
