package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.ErpB2bPurchaseOrderModel;
import com.ruoyi.model.ErpPurchaseOrderModel;
import com.ruoyi.model.domain.ErpB2bPurchaseOrder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2023-06-25
 */
public interface IErpB2bPurchaseOrderService extends IService<ErpB2bPurchaseOrder> {

    boolean purchaseOrderSnExists(String purchaseOrderSn);

    ErpB2bPurchaseOrderModel getModelById(Long id);

    ErpB2bPurchaseOrderModel getB2bModelById(Long id);

    void paymentPurchaseAmount(Long purchaseId, BigDecimal payAmount, BigDecimal exchangeRate_HKD, BigDecimal Amount_HKD);

    Map<String, Object> getReportMap(Long id);

    boolean approvePurchaseOrder(ErpB2bPurchaseOrder purchaseOrderModel);

    Boolean compareAmount(Long purchaseId);

    List<ErpB2bPurchaseOrder> getB2bPurchaseList(ErpB2bPurchaseOrderModel erpB2bPurchaseOrder);
}
