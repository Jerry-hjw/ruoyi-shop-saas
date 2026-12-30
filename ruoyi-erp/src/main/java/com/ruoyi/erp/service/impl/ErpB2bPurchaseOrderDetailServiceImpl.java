package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.erp.mapper.ErpB2bPurchaseOrderDetailMapper;
import com.ruoyi.erp.mapper.ErpPurchaseOrderDetailMapper;
import com.ruoyi.erp.service.IErpB2bPurchaseOrderDetailService;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.PurchaseDtlPriceQuery;
import com.ruoyi.model.domain.ErpB2bPurchaseOrder;
import com.ruoyi.model.domain.ErpB2bPurchaseOrderDetail;
import com.ruoyi.model.domain.ErpPurchaseOrderDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2023-06-25
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpB2bPurchaseOrderDetailServiceImpl extends ServiceImpl<ErpB2bPurchaseOrderDetailMapper, ErpB2bPurchaseOrderDetail> implements IErpB2bPurchaseOrderDetailService {

    private final ErpB2bPurchaseOrderDetailMapper b2bPurchaseOrderDetailMapper;

    public void savePurchaseOrderDetail(ErpB2bPurchaseOrder purchaseOrder, List<ErpB2bPurchaseOrderDetailModel> purchaseOrderDetailList) {
        List<ErpB2bPurchaseOrderDetail> updateList = new ArrayList<>();
        for (ErpB2bPurchaseOrderDetailModel detailModel : purchaseOrderDetailList) {
            ErpB2bPurchaseOrderDetail purchaseOrderDetail = new ErpB2bPurchaseOrderDetail();
            purchaseOrderDetail.setPurchaseId(purchaseOrder.getId());
            purchaseOrderDetail.setProductId(detailModel.getProductId());
            purchaseOrderDetail.setSkuStockId(detailModel.getProductSkuId());
            purchaseOrderDetail.setPurchaseQuantity(detailModel.getQuantity());
            purchaseOrderDetail.setPrice(detailModel.getPrice());
            purchaseOrderDetail.setUnitId(detailModel.getUnitId());
            if(detailModel.getIsRemovable() != null && detailModel.getIsRemovable() == 1){
                purchaseOrderDetail.setPackingQty(detailModel.getPackingQty());
            }else {
                purchaseOrderDetail.setPackingQty(1);
            }
            if(purchaseOrder.getExchangeRate() != null) {
                purchaseOrderDetail.setTransactionPrice(detailModel.getPrice().multiply(purchaseOrder.getExchangeRate()).setScale(2, RoundingMode.HALF_UP));
            }
            updateList.add(purchaseOrderDetail);
        }
        this.saveBatch(updateList);
    }

    @Override
    public void updatePurchaseOrderDetail(Long purchaseId, BigDecimal rate, BigDecimal incidental, List<ErpB2bPurchaseOrderDetailModel> purchaseOrderDetailList) {
        BigDecimal singleIncidental = BigDecimal.ZERO;
        if (incidental.compareTo(BigDecimal.ZERO) > 0){
            int count = 0;
            for (ErpB2bPurchaseOrderDetailModel detailModel : purchaseOrderDetailList) {
                count += detailModel.getPackingQty() * detailModel.getQuantity();
            }
            singleIncidental = incidental.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
        }

        List<ErpB2bPurchaseOrderDetail> updateList = new ArrayList<>();
        for (ErpB2bPurchaseOrderDetailModel detailModel : purchaseOrderDetailList) {
            ErpB2bPurchaseOrderDetail purchaseOrderDetail = new ErpB2bPurchaseOrderDetail();
            purchaseOrderDetail.setId(detailModel.getId());
            purchaseOrderDetail.setPrice(detailModel.getPrice());
            purchaseOrderDetail.setPurchaseQuantity(detailModel.getQuantity());
            purchaseOrderDetail.setTariffAmount(detailModel.getTariffAmount());
            purchaseOrderDetail.setIncidentalAmount(singleIncidental.multiply(new BigDecimal(detailModel.getPackingQty())).setScale(2, RoundingMode.HALF_UP));
            purchaseOrderDetail.setTransactionPrice(detailModel.getPrice().multiply(rate).setScale(2, RoundingMode.HALF_UP));
            updateList.add(purchaseOrderDetail);
        }
        this.updateBatchById(updateList);
    }

    @Override
    public List<ErpB2bPurchaseOrderDetailModel> getDetailByPurchaseId(Long id) {
        return b2bPurchaseOrderDetailMapper.getDetailByPurchaseId(id);
    }
    @Override
    public List<ErpB2bPurchaseOrderDetail> getListById(Long id){
        LambdaQueryWrapper<ErpB2bPurchaseOrderDetail> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpB2bPurchaseOrderDetail::getPurchaseId,id);
        return list(lqw);
    }

    @Override
    public List<ErpB2bPurchaseOrderDetail> getPurchaseDetail(Long id) {
        return b2bPurchaseOrderDetailMapper.getPurchaseDetail(id);
    }

    @Override
    public ErpB2bPurchaseOrderDetail getPurchaseOrder(Long productId, Long skuId) {
        ErpB2bPurchaseOrderDetail erpPurchaseOrderDetail = new ErpB2bPurchaseOrderDetail();
        PurchaseDtlPriceQuery purchaseDtlPriceQuery = b2bPurchaseOrderDetailMapper.getMinAndMAXPurchasePrice(productId, skuId);
        erpPurchaseOrderDetail.setLowPurchaseUniPrice(purchaseDtlPriceQuery.getMinPrice());
        erpPurchaseOrderDetail.setHighPurchaseUniPrice(purchaseDtlPriceQuery.getMaxPrice());
        return erpPurchaseOrderDetail;
    }
}
