package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpQuotationProduct;
import com.ruoyi.erp.mapper.ErpPurchaseOrderDetailMapper;
import com.ruoyi.erp.mapper.ErpQuotationMapper;
import com.ruoyi.erp.mapper.ErpQuotationProductMapper;
import com.ruoyi.model.ErpQuotationModel;
import com.ruoyi.erp.service.IErpQuotationProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author ligenlin
 * @create 2022-05:17-11:34
 */
@Service
public class ErpQuotationProductServiceImpl extends ServiceImpl<ErpQuotationProductMapper, ErpQuotationProduct> implements IErpQuotationProductService {

    @Autowired
    private ErpPurchaseOrderDetailMapper erpPurchaseOrderDetailMapper;

    @Autowired
    private  ErpQuotationMapper erpQuotationMapper;

    @Override
    public List<ErpQuotationModel> findList(ErpQuotationModel erpQuotation) {
        return baseMapper.findList(erpQuotation);
    }

    @Override
    public Long getProductCombinIdByProductMainId(Long productId) {
        return baseMapper.getProductCombinIdByProductMainId(productId);
    }

    @Override
    public List<Long> getProductMainIdByProductCombinId(Long productId) {
        return baseMapper.getProductMainIdByProductCombinId(productId);
    }


    @Override
    public Map<String, Object> getQuotationRecode(ErpQuotationModel erpQuotation) {
        // 4/0.75 +1 = 6
        Map<String, Object> respMap = new HashMap<>(6);
        //查询出相关联的商品
        List<Long> productIdList = getProductId(
                erpQuotation.getIsRemovable(),
                erpQuotation.getProductId());
        erpQuotation.setQueryProductIdList(productIdList);
        Integer packingQty = 1;
        if (erpQuotation.getIsRemovable() != null && erpQuotation.getIsRemovable() == 1) {
            Integer qty = erpPurchaseOrderDetailMapper.getPackingQty(erpQuotation.getProductId());
            packingQty = qty == null ? packingQty : qty;
        }
        erpQuotation.setPackingQty(packingQty);
        List<ErpQuotationModel> list = baseMapper.getAllQuotationRecode(erpQuotation);

        //列表数据
        respMap.put("list", list);
        respMap.put("total", list.size());

       // DateFormat sdf = new SimpleDateFormat("yyyy-MM");
        List<String> dateList = list.stream()
                .map(item->item.getQuotationMonth())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        respMap.put("dateList", dateList);

        List<String> supplierIdList = list.stream()
                .map(i -> i.getSupplierId() + "_" + i.getProductId()
        ).collect(Collectors.toList());

        Map<String, List<BigDecimal>> lineMap = new HashMap<>();
        List<BigDecimal> tempPriceList;

        for (String supplierId : supplierIdList) {
            tempPriceList = new ArrayList<>();
            BigDecimal datePrice = null;
            lineMap.put(supplierId, tempPriceList);

            for (String date : dateList) {
                for (ErpQuotationModel model : list) {
                    if (supplierId.equals(model.getSupplierId() + "_" + model.getProductId())
                            && date.equals(model.getQuotationMonth())) {
                        datePrice = packingQty == 1 ? model.getSinglePrice() : model.getBoxPrice();
                    }
                }
                if (datePrice != null) {
                    tempPriceList.add(datePrice);
                } else {
                    if (tempPriceList.size() > 1) {
                        tempPriceList.add(tempPriceList.get(tempPriceList.size() - 1));
                    } else {
                        tempPriceList.add(BigDecimal.ZERO);
                    }
                }
            }
        }
        respMap.put("lineMap", lineMap);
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
            productId = getProductCombinIdByProductMainId(productId);
        }
        productIdList.add(productId);
        //根据单品查出所有复合商品
        List<Long> productIds = getProductMainIdByProductCombinId(productId);
        if (!CollectionUtils.isEmpty(productIds)) {
            productIdList.addAll(productIds);
        }
        return productIdList;
    }


}
