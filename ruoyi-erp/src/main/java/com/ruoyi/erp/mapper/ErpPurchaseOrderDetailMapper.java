package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpPurchaseOrderDetail;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.PurchaseDtlPriceQuery;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 【采购单详细】Mapper接口
 *
 * @author ruoyi
 * @date 2021-10-28
 */
public interface ErpPurchaseOrderDetailMapper extends BaseMapper<ErpPurchaseOrderDetail> {

    @MapKey("name")
    Map<String, Integer> getQuantityMap(@Param("id") Long purchaseOrderId);

    List<ErpPurchaseOrderDetailModel> getDetailByPurchaseId(@Param("id") Long id);

    List<ErpPurchaseOrderDetail> getPurchaseDetail(@Param("id") Long id);


    List<ErpPurchaseOrderDetailModel> findAll(ErpPurchaseOrderDetailModel purchaseOrderDetail);

    /**
     * 获取所有商品的采购记录 包括单品和复合商品
     * @param purchaseOrderDetail
     * @return
     */
    List<ErpPurchaseOrderDetailModel> getAllPurchaseRecode(ErpPurchaseOrderDetailModel purchaseOrderDetail);

//    BigDecimal getMaxPurchasePriceByProductIdAndSkuId(@Param("productId")Long productId, @Param("skuId")Long skuId);

    //    BigDecimal getMinPurchasePriceByProductIdAndSkuId(@Param("productId")Long productId, @Param("skuId")Long skuId);
    PurchaseDtlPriceQuery getMinAndMAXPurchasePrice(@Param("productId") Long productId, @Param("skuId") Long skuId);

    BigDecimal getLastPurchasePrice(@Param("productId") Long productId, @Param("skuId") Long skuId);


    BigDecimal getPurchasePriceMax(@Param("productId") Long productId, @Param("skuId") Long skuId);

    BigDecimal getPurchasePriceMin(@Param("productId") Long productId, @Param("skuId") Long skuId);

    Map<String,Object> getPurchasePriceNew(@Param("productId") Long productId, @Param("skuId") Long skuId);

    Integer getPackingQty(Long productId);
}
