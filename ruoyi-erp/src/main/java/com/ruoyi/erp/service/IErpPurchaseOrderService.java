package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpPurchaseOrder;
import com.ruoyi.model.ErpPurchaseOrderModel;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 【采购单】Service接口
 *
 * @author ruoyi
 * @date 2021-10-28
 */
public interface IErpPurchaseOrderService extends IService<ErpPurchaseOrder> {

    void savePurchaseOrder(ErpPurchaseOrderModel purchaseOrderModel);

    ErpPurchaseOrderModel getModelById(Long id);

    Map<String, Object> getReportMap(Long id);

    Integer checkProductExist(Long productId);

    Long getPurchaseQty(Integer erpPurchaseOrderStatu, Integer erpPurchaseOrderDeliveryStatu, Long productId, Long skuId);

    boolean ApprovePurchaseOrder(ErpPurchaseOrder purchaseOrderModel);

    boolean cancelPurchaseOrder(ErpPurchaseOrder erpPurchaseOrder);

    Boolean compareAmount(Long purchaseId);

    void  paymentPurchaseAmount(Long purchaseId, BigDecimal payAmount, BigDecimal exchangeRate_HKD, BigDecimal Amount_HKD);
    void reCalPaymentExhcnageRate(Long purchaseId, Integer orderType);

}
