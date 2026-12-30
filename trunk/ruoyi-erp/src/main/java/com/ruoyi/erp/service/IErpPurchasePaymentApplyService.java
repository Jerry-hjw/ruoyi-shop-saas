package com.ruoyi.erp.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.model.domain.ErpPurchasePaymentApply;
import com.ruoyi.model.ErpPurchasePaymentApplyModel;

import java.util.List;

/**
 * 采购支付Service接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface IErpPurchasePaymentApplyService extends IService<ErpPurchasePaymentApply> {

    List<ErpPurchasePaymentApplyModel> getListByQuery(ErpPurchasePaymentApplyModel query);

    List<ErpPurchasePaymentApply> getListByPlanID(Long PlanID);
    ErpPurchasePaymentApplyModel getPaymentApplyDetails(Long id);

    Boolean doUploadPic(ErpPurchasePaymentApplyModel model);

    CapitalPoolResultEnums doCancel(ErpPurchasePaymentApplyModel model);

    boolean doApprove(ErpPurchasePaymentApplyModel model);

    boolean doAuditor(Long applyid,Long auditorID);
}
