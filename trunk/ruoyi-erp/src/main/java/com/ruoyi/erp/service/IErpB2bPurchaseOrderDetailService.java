package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.domain.ErpB2bPurchaseOrder;
import com.ruoyi.model.domain.ErpB2bPurchaseOrderDetail;
import com.ruoyi.model.domain.ErpPurchaseOrderDetail;

import java.math.BigDecimal;
import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2023-06-25
 */
public interface IErpB2bPurchaseOrderDetailService extends IService<ErpB2bPurchaseOrderDetail> {

    void savePurchaseOrderDetail(ErpB2bPurchaseOrder purchaseOrder, List<ErpB2bPurchaseOrderDetailModel> purchaseOrderDetailList);

    void updatePurchaseOrderDetail(Long purchaseId, BigDecimal rate, BigDecimal incidental, List<ErpB2bPurchaseOrderDetailModel> purchaseOrderDetailList);

    List<ErpB2bPurchaseOrderDetailModel> getDetailByPurchaseId(Long id);

    List<ErpB2bPurchaseOrderDetail> getListById(Long id);

    List<ErpB2bPurchaseOrderDetail> getPurchaseDetail(Long id);

    ErpB2bPurchaseOrderDetail getPurchaseOrder(Long productId, Long skuId);
}
