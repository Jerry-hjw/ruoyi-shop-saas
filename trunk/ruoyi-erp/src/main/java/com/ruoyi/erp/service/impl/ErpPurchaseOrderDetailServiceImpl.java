package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.mapper.ErpB2bPurchaseOrderDetailMapper;
import com.ruoyi.erp.mapper.ErpPurchaseOrderDetailMapper;
import com.ruoyi.erp.mapper.ErpQuotationProductMapper;
import com.ruoyi.erp.service.IErpPurchaseOrderDetailService;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.PurchaseDtlPriceQuery;
import com.ruoyi.model.domain.ErpPurchaseOrderDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 【采购单详细】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpPurchaseOrderDetailServiceImpl extends ServiceImpl<ErpPurchaseOrderDetailMapper, ErpPurchaseOrderDetail> implements IErpPurchaseOrderDetailService {

    private final ErpPurchaseOrderDetailMapper purchaseOrderDetailMapper;
    private final ErpQuotationProductMapper erpQuotationProductMapper;
    private final ErpB2bPurchaseOrderDetailMapper erpB2bQuotationProductMapper;

    @Override
    public Map<String, Integer> getQuantityMap(Long purchaseOrderId) {
        return purchaseOrderDetailMapper.getQuantityMap(purchaseOrderId);
    }

    @Override
    public List<ErpPurchaseOrderDetailModel> getDetailByPurchaseId(Long id) {
        return purchaseOrderDetailMapper.getDetailByPurchaseId(id);
    }

    @Override
    public List<ErpPurchaseOrderDetail> getPurchaseDetail(Long id) {
        return purchaseOrderDetailMapper.getPurchaseDetail(id);
    }

    @Override
    public ErpPurchaseOrderDetail getPurchaseOrder(Long productId, Long skuId) {
        ErpPurchaseOrderDetail erpPurchaseOrderDetail = new ErpPurchaseOrderDetail();
        PurchaseDtlPriceQuery purchaseDtlPriceQuery = purchaseOrderDetailMapper.getMinAndMAXPurchasePrice(productId, skuId);
        erpPurchaseOrderDetail.setLowPurchaseUniPrice(purchaseDtlPriceQuery.getMinPrice());
        erpPurchaseOrderDetail.setHighPurchaseUniPrice(purchaseDtlPriceQuery.getMaxPrice());
        return erpPurchaseOrderDetail;
    }

    @Override
    public PurchaseDtlPriceQuery QueryMaxAndLastPric(Long productId, Long skuId) {

        PurchaseDtlPriceQuery result = purchaseOrderDetailMapper.getMinAndMAXPurchasePrice(productId, skuId);
        BigDecimal LastPrice = purchaseOrderDetailMapper.getLastPurchasePrice(productId, skuId);
        if (LastPrice == null) {
            LastPrice = BigDecimal.ZERO;
        }
        result.setLastPrice(LastPrice);
        return result;

    }

    @Override
    public Map<String, BigDecimal> getPurchasePrice(Long productId, Long skuId) {
        Map<String, BigDecimal> map = new HashMap<>(16);
        BigDecimal purchasePriceMax ,purchasePriceMin ,purchasePriceNew ;
        BigDecimal b2bPurchasePriceMax,b2bPurchasePriceMin,b2bPurchasePriceNew ,newPrice = BigDecimal.ZERO;

        purchasePriceMax = baseMapper.getPurchasePriceMax(productId,skuId)!=null?baseMapper.getPurchasePriceMax(productId,skuId):BigDecimal.ZERO;
        purchasePriceMin = baseMapper.getPurchasePriceMin(productId, skuId) != null ? baseMapper.getPurchasePriceMin(productId, skuId) : BigDecimal.ZERO;
        Map<String, Object> purchasePriceNewMap = baseMapper.getPurchasePriceNew(productId, skuId);

        PurchaseDtlPriceQuery b2bPurchasePrice = erpB2bQuotationProductMapper.getMinAndMAXPurchasePrice(productId, skuId);
        b2bPurchasePriceMax =  b2bPurchasePrice.getMaxPrice()==null?BigDecimal.ZERO:b2bPurchasePrice.getMaxPrice();
        b2bPurchasePriceMin =  b2bPurchasePrice.getMinPrice()==null?BigDecimal.ZERO:b2bPurchasePrice.getMinPrice();
        Map<String, Object> b2bPurchasePriceNewMap = erpB2bQuotationProductMapper.getNewPurchasePrice(productId, skuId);

        if (purchasePriceNewMap != null && b2bPurchasePriceNewMap != null) {
            LocalDateTime purchaseTime = (LocalDateTime)purchasePriceNewMap.get("approveTime");
            LocalDateTime b2bPurchaseTime = (LocalDateTime)b2bPurchasePriceNewMap.get("approveTime");

            boolean diffTime = purchaseTime.isAfter(b2bPurchaseTime);

            purchasePriceNew = purchasePriceNewMap.get("price")==null?BigDecimal.ZERO:(BigDecimal) purchasePriceNewMap.get("price");
            b2bPurchasePriceNew = b2bPurchasePriceNewMap.get("price")==null?BigDecimal.ZERO:(BigDecimal)b2bPurchasePriceNewMap.get("price");
            newPrice = diffTime ? purchasePriceNew : b2bPurchasePriceNew;
        }else if(purchasePriceNewMap != null && b2bPurchasePriceNewMap == null){
            purchasePriceNew = purchasePriceNewMap.get("price")==null?BigDecimal.ZERO:(BigDecimal) purchasePriceNewMap.get("price");
            newPrice = purchasePriceNew;
        }else if(purchasePriceNewMap == null && b2bPurchasePriceNewMap != null){
            b2bPurchasePriceNew = b2bPurchasePriceNewMap.get("price")==null?BigDecimal.ZERO:(BigDecimal)b2bPurchasePriceNewMap.get("price");
            newPrice = b2bPurchasePriceNew;
        }

        BigDecimal max = BigDecimal.ZERO, min = BigDecimal.ZERO;
        if(purchasePriceMax.compareTo(BigDecimal.ZERO) > 0 && b2bPurchasePriceMax.compareTo(BigDecimal.ZERO) > 0){
            max = purchasePriceMax.compareTo(b2bPurchasePriceMax)>0?purchasePriceMax:b2bPurchasePriceMax;
        } else {
            if(purchasePriceMax.compareTo(BigDecimal.ZERO) > 0){
                max = purchasePriceMax;
            } else if(b2bPurchasePriceMax.compareTo(BigDecimal.ZERO) > 0){
                max = b2bPurchasePriceMax;
            }
        }
        if(purchasePriceMin.compareTo(BigDecimal.ZERO) > 0 && b2bPurchasePriceMin.compareTo(BigDecimal.ZERO) > 0){
            min = purchasePriceMin.compareTo(b2bPurchasePriceMin)<0?purchasePriceMin:b2bPurchasePriceMin;
        } else {
            if(purchasePriceMin.compareTo(BigDecimal.ZERO) > 0){
                min = purchasePriceMin;
            } else if(b2bPurchasePriceMin.compareTo(BigDecimal.ZERO) > 0){
                min = b2bPurchasePriceMin;
            }
        }
        map.put("purchasePriceMax", max);
        map.put("purchasePriceMin", min);
        map.put("purchasePriceNew", newPrice);
        return map;
    }

    /**
     * 获取采购记录，用于调价单 和 采购单 单个商品详细 列表和图表
     *
     * @param purchaseOrderDetail
     * @return
     */
    @Override
    public Map<String, Object> getPurchaseRecode(ErpPurchaseOrderDetailModel purchaseOrderDetail) {
        // 7/0.75 + 1
        Map<String, Object> respMap = new HashMap<>(10);
        //查询出相关联的商品
        List<Long> productIdList = getProductId(
                purchaseOrderDetail.getIsRemovable(),
                purchaseOrderDetail.getProductId());

        purchaseOrderDetail.setQueryProductIdList(productIdList);
        Integer packingQty = 1;
        if (purchaseOrderDetail.getIsRemovable() != null && purchaseOrderDetail.getIsRemovable() == 1) {
            Integer qty =baseMapper.getPackingQty(purchaseOrderDetail.getProductId());
            packingQty = qty == null ? packingQty : qty;
        }
        purchaseOrderDetail.setPackingQty(packingQty);
        List<ErpPurchaseOrderDetailModel> list = new ArrayList<>();
        if(purchaseOrderDetail.getPurchaseType() == 0) {
            list = baseMapper.getAllPurchaseRecode(purchaseOrderDetail);
        } else {
            List<ErpB2bPurchaseOrderDetailModel> b2bList = erpB2bQuotationProductMapper.getAllPurchaseRecode(purchaseOrderDetail);
            ErpPurchaseOrderDetailModel model = null;
            for(ErpB2bPurchaseOrderDetailModel b2bModel : b2bList){
                model = new ErpPurchaseOrderDetailModel();
                model.setPurchaseId(b2bModel.getPurchaseId());
                model.setPrice(b2bModel.getPrice());
                model.setPurchasePrice(b2bModel.getPrice());
                model.setTransactionPrice(b2bModel.getTransactionAmount());
                model.setExchangeRate(b2bModel.getExchangeRate());
                model.setCurrency(b2bModel.getCurrency());
                model.setPurchaseQuantity(b2bModel.getQuantity());
                model.setSupplierId(b2bModel.getSupplierId());
                model.setCreateTime(b2bModel.getCreateTime());
                model.setProductId(b2bModel.getProductId());
                model.setProductName(b2bModel.getProductName());
                model.setSinglePrice(b2bModel.getSinglePrice());
                model.setBoxPrice(b2bModel.getBoxPrice());
                list.add(model);
            }
        }
        //列表数据
        respMap.put("list", list);
        respMap.put("total", list.size());
        if (list.size() > 0) {
            DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<String> dateList = list.stream()
                    .map(ErpPurchaseOrderDetailModel::getCreateTime)
                    .distinct()
                    .sorted(Comparator.comparing(Date::getTime))
                    .map(sdf::format)
                    .collect(Collectors.toList());
            respMap.put("dateList", dateList);
            List<BigDecimal> priceList;
            for (Long productId : productIdList) {
                priceList = new ArrayList<>();

                for (String date : dateList) {
                    BigDecimal purchase = null;
                    for (ErpPurchaseOrderDetailModel model : list) {
                        if (!productId.equals(model.getProductId())) {
                            continue;
                        }
                        if (date.equals(sdf.format(model.getCreateTime()))) {
                            if (packingQty == 1) {
                                purchase = model.getSinglePrice();
                            }else{
                                purchase = model.getBoxPrice();
                            }
                        }
                        if (purchase == null) {
                            purchase = BigDecimal.ZERO;
                        }
                    }

                    priceList.add(purchase);
                }
                respMap.put("priceList" + "_" + productId, priceList);
            }
        }

        return respMap;
    }


    /**
     *  如果是单品 ，把它的复合商品也带出来
     *  如果是复合商品 ，把它的单品和复合商品也带出来
     * @return
     */
    private List<Long> getProductId(Integer isRemovable,Long productId) {

        List<Long> productIdList = new ArrayList<>();
        // 复合商品则要查出关联的单品和单品关联的复合商品的相关数据
        if (isRemovable != null && isRemovable == 1) {
            //查询单品
            productId = erpQuotationProductMapper.getProductCombinIdByProductMainId(productId);
        }
        productIdList.add(productId);
        //根据单品查出所有复合商品
        List<Long> productIds = erpQuotationProductMapper.getProductMainIdByProductCombinId(productId);
        if (!CollectionUtils.isEmpty(productIds)) {
            productIdList.addAll(productIds);
        }
        return productIdList;
    }
}
