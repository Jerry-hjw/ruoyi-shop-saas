package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpPurchaseOrderDelivery;
import com.ruoyi.model.domain.ErpPurchaseOrderDeliveryDetail;
import com.ruoyi.erp.mapper.ErpPurchaseOrderDeliveryDetailMapper;
import com.ruoyi.model.ErpPurchaseOrderDeliveryDetailModel;
import com.ruoyi.erp.service.IErpPurchaseOrderDeliveryDetailService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ErpPurchaseOrderDeliveryDetailServiceImpl extends ServiceImpl<ErpPurchaseOrderDeliveryDetailMapper, ErpPurchaseOrderDeliveryDetail> implements IErpPurchaseOrderDeliveryDetailService {
    @Override
    public void saveErpPurchaseOrderDeliveryDetail(ErpPurchaseOrderDelivery erpPurchaseOrderDelivery, List<ErpPurchaseOrderDeliveryDetailModel> modelList) {
        ErpPurchaseOrderDeliveryDetail erpPurchaseOrderDeliveryDetail;
        List<ErpPurchaseOrderDeliveryDetail> list = new ArrayList<>();
        for (ErpPurchaseOrderDeliveryDetailModel detail : modelList) {
            erpPurchaseOrderDeliveryDetail = new ErpPurchaseOrderDeliveryDetail();
            erpPurchaseOrderDeliveryDetail.setPurchaseOrderDeliveryId(erpPurchaseOrderDelivery.getId());
            erpPurchaseOrderDeliveryDetail.setProductId(detail.getProductId());
            if (detail.getProductSkuId() != null) {
                erpPurchaseOrderDeliveryDetail.setSkuStockId(detail.getProductSkuId());
            }
            erpPurchaseOrderDeliveryDetail.setUnitId(detail.getUnitId());
            erpPurchaseOrderDeliveryDetail.setPackageQty(detail.getPackingQty());
            erpPurchaseOrderDeliveryDetail.setPurchaseQty(detail.getPurchaseQuantity());
            erpPurchaseOrderDeliveryDetail.setDeliveryQty(detail.getDeliveryQty());
            erpPurchaseOrderDeliveryDetail.setInStockQuantity(0);
            erpPurchaseOrderDeliveryDetail.setCompleteQty(0L);
            list.add(erpPurchaseOrderDeliveryDetail);
        }
        super.saveBatch(list);
    }

    @Override
    public List<ErpPurchaseOrderDeliveryDetailModel> getDeliveryList(Long purchaseDeliveryId) {
        return baseMapper.getDeliveryList(purchaseDeliveryId);
    }

}
