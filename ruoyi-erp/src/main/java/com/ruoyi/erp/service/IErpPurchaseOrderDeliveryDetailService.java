package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpPurchaseOrderDelivery;
import com.ruoyi.model.domain.ErpPurchaseOrderDeliveryDetail;
import com.ruoyi.model.ErpPurchaseOrderDeliveryDetailModel;

import java.util.List;

public interface IErpPurchaseOrderDeliveryDetailService extends IService<ErpPurchaseOrderDeliveryDetail> {
    void saveErpPurchaseOrderDeliveryDetail(ErpPurchaseOrderDelivery erpPurchaseOrderDelivery, List<ErpPurchaseOrderDeliveryDetailModel> modelList);

    List<ErpPurchaseOrderDeliveryDetailModel> getDeliveryList(Long id);
}
