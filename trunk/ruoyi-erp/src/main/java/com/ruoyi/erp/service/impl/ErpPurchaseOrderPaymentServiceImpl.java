package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.ErpPurchaseOrderPaymentStatus;
import com.ruoyi.model.domain.ErpPurchaseOrderPayment;
import com.ruoyi.erp.mapper.ErpPurchaseOrderDetailMapper;
import com.ruoyi.erp.mapper.ErpPurchaseOrderPaymentMapper;
import com.ruoyi.erp.mapper.ErpQuotationProductMapper;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.erp.service.IErpPurchaseOrderPaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 【采购单】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@Service
public class ErpPurchaseOrderPaymentServiceImpl extends ServiceImpl<ErpPurchaseOrderPaymentMapper, ErpPurchaseOrderPayment>
        implements IErpPurchaseOrderPaymentService {

    @Autowired
    private ErpPurchaseOrderPaymentMapper purchaseOrderPaymentMapper;

    @Autowired
    private ErpPurchaseOrderDetailMapper erpPurchaseOrderDetailMapper;

    @Autowired
    private ErpQuotationProductMapper erpQuotationProductMapper;


    @Override
    public boolean create(ErpPurchaseOrderPayment payment) {

        payment.setCreateTime(new Date());
        payment.setStatus(ErpPurchaseOrderPaymentStatus.CREATED.getCode());
        return purchaseOrderPaymentMapper.insert(payment) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status, Long operatorId) {

        if (ErpPurchaseOrderPaymentStatus.APPROVED.getCode().equals(status)) {
            return lambdaUpdate().eq(ErpPurchaseOrderPayment::getId, id)
                    .set(ErpPurchaseOrderPayment::getStatus, status)
                    .set(ErpPurchaseOrderPayment::getApproveTime, new Date())
                    .set(ErpPurchaseOrderPayment::getApprover, status)
                    .update();
        } else if (ErpPurchaseOrderPaymentStatus.COMPLETE.getCode().equals(status)) {
            return lambdaUpdate().eq(ErpPurchaseOrderPayment::getId, id)
                    .set(ErpPurchaseOrderPayment::getStatus, status)
                    .set(ErpPurchaseOrderPayment::getCompleteTime, new Date())
                    .update();
        } else if (ErpPurchaseOrderPaymentStatus.CANCEL.getCode().equals(status)) {
            return lambdaUpdate().eq(ErpPurchaseOrderPayment::getId, id)
                    .set(ErpPurchaseOrderPayment::getStatus, status)
                    .set(ErpPurchaseOrderPayment::getApproveTime, new Date())
                    .update();
        }


        return false;
    }

    /**
     *  如果是单品 ，把它的复合商品也带出来
     *  如果是复合商品 ，把它的单品和复合商品也带出来
     * @return
     */
    @Override
    public Map<String, Object> getListOrder(Integer isRemovable,Long productId,Long productSkuId) {
        //ErpPurchaseOrderDetailModel purchaseOrderDetail = new ErpPurchaseOrderDetailModel();
        //purchaseOrderDetail.setHaveSku(productSkuId != null);

        List<Long> queryProductList = new ArrayList<>();

        Map<String, Object> idMap = new HashMap<>(3);


        /**
         * 复合商品则要查出关联的单品和单品关联的复合商品的相关数据
         */
        if (isRemovable != null && isRemovable == 1) {
            //复合商品
            /*ErpQuotationModel removableSearch = new ErpQuotationModel();
            BeanUtils.copyProperties(purchaseOrderDetail, removableSearch);*/
            //productMap.put(productId, 1);
            //查询单品
            productId = erpQuotationProductMapper.getProductCombinIdByProductMainId(productId);
        }
        idMap.put("productId", productId);
        //根据单品查出所有复合商品
        List<Long> productIds = erpQuotationProductMapper.getProductMainIdByProductCombinId(productId);
        if (!CollectionUtils.isEmpty(productIds)) {
            idMap.put("productIds", productIds);
           // queryProductList.addAll(productIds);
        }


        /*if (queryProductList.size() > 1) {
            purchaseOrderDetail.setProductId(null);
            purchaseOrderDetail.setQueryProductIdList(queryProductList);
        } else {
            purchaseOrderDetail.setQueryProductIdList(null);
        }*/

        return idMap;
    }

    @Override
    public List<ErpPurchaseOrderDetailModel> findAll(ErpPurchaseOrderDetailModel purchaseOrderDetail) {
        return erpPurchaseOrderDetailMapper.findAll(purchaseOrderDetail);
    }

    @Override
    public Map<String, Object> purchaseRecode(ErpPurchaseOrderDetailModel purchaseOrderDetail) {
        //7/0.75 + 1
        Map<String, Object> respMap = new HashMap<>(10);
        //查询出相关联的商品
        Map<String, Object> productIdMap = getListOrder(
                purchaseOrderDetail.getIsRemovable(),
                purchaseOrderDetail.getProductId(),
                purchaseOrderDetail.getProductSkuId());
        purchaseOrderDetail.setProductId((Long) productIdMap.get("productId"));

        if (productIdMap.containsKey("productIds")) {
            purchaseOrderDetail.setQueryProductIdList((List<Long>) productIdMap.get("productIds"));
        }
       // purchaseOrderDetail.setHaveSku(purchaseOrderDetail.getProductSkuId() != null);

        List<ErpPurchaseOrderDetailModel> list = findAll(purchaseOrderDetail);
        respMap.put("list", list);
        respMap.put("total", list.size());

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        /*Set<String> dateSet = new HashSet<>();
        for (Object model : list){
            dateSet.add(sdf.format(((ErpPurchaseOrderDetailModel)model).getCreateTime()));
        }
//        List<String> dateList = new ArrayList<>(dateSet);
        Collections.sort(dateList);
        respMap.put("dateList", dateList);*/
        //
        List<String> dateList = list.stream()
                .map(ErpPurchaseOrderDetailModel::getCreateTime)
                .distinct()
                .sorted(Comparator.comparing(Date::getTime))
                .map(sdf::format)
                .collect(Collectors.toList());


        List<BigDecimal> priceList = new ArrayList<>();
        List<Integer> numList = new ArrayList<>();

        if (list.size() == 1) {
            ErpPurchaseOrderDetailModel model = list.get(0);
            for (String date : dateList) {
                BigDecimal purchase = null;
                Integer num = null;
                if (date.equals(sdf.format(model.getCreateTime()))) {
                    purchase = model.getPurchasePrice()==null? BigDecimal.ZERO:model.getPurchasePrice();
                    num = model.getPurchaseQuantity() == null ? 0 : model.getPurchaseQuantity();
                }
                priceList.add(purchase);
                numList.add(num);
            }
            respMap.put("priceList", priceList);
            respMap.put("numList", numList);


        } /*else {
            for (Long productId : queryProductList) {
                priceList = new ArrayList<>();
                numList = new ArrayList<>();

                for (String date : dateList) {
                    BigDecimal purchase = null;
                    Integer num = null;
                    for (ErpPurchaseOrderDetailModel model : list) {
                        if (!productId.equals(model.getProductId())) {
                            continue;
                        }
                        if (date.equals(sdf.format(model.getCreateTime()))) {
                            purchase = model.getPurchasePrice();
                            num = model.getPurchaseQuantity();
                        }
                        if (purchase == null) {
                            purchase = BigDecimal.ZERO;
                        }
                        if (num == null) {
                            num = 0;
                        }
                    }

                    priceList.add(purchase);
                    numList.add(num);
                }
                boolean isAllZero = true;
                for (Integer value : numList) {
                    if (value != null && value != 0) {
                        isAllZero = false;
                        break;
                    }
                }
                if (!isAllZero) {
                    respMap.put("priceList" + "_" + productId, priceList);
                    respMap.put("numList" + "_" + productId, numList);
                }
            }
        }*/
        return respMap;
    }
}
