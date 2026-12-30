package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpPurchaseOrderDetail;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.PurchaseDtlPriceQuery;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 【采购单详细】Service接口
 *
 * @author ruoyi
 * @date 2021-10-28
 */
public interface IErpPurchaseOrderDetailService extends IService<ErpPurchaseOrderDetail> {

    Map<String, Integer> getQuantityMap(Long purchaseOrderId);

    List<ErpPurchaseOrderDetailModel> getDetailByPurchaseId(Long id);

    List<ErpPurchaseOrderDetail> getPurchaseDetail(Long id);

    ErpPurchaseOrderDetail getPurchaseOrder(Long productId, Long skuId);

    PurchaseDtlPriceQuery QueryMaxAndLastPric(Long productId, Long skuId);

    /**
     * 获取采购价 最高 最低 最新
     * @param productId
     * @param skuId
     * @return
     */
    Map<String, BigDecimal> getPurchasePrice(Long productId, Long skuId);

    Map<String,Object> getPurchaseRecode(ErpPurchaseOrderDetailModel purchaseOrderDetail);

}
