package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpPurchaseOrderPayment;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;

import java.util.List;
import java.util.Map;

/**
 * 【采购单 付款】Service接口
 *
 * @author ruoyi
 * @date 2021-10-28
 */
public interface IErpPurchaseOrderPaymentService extends IService<ErpPurchaseOrderPayment> {

    boolean create(ErpPurchaseOrderPayment payment);

    boolean updateStatus(Long id, Integer status, Long operatorId);

    Map<String, Object> getListOrder(Integer isRemovable,Long productId,Long productSkuId);

    List<ErpPurchaseOrderDetailModel> findAll(ErpPurchaseOrderDetailModel purchaseOrderDetail);

    Map<String,Object> purchaseRecode(ErpPurchaseOrderDetailModel purchaseOrderDetail);
}
