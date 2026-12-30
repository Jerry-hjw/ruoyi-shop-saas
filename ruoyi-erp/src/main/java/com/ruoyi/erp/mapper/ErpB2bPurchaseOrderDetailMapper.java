package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import com.ruoyi.model.PurchaseDtlPriceQuery;
import com.ruoyi.model.domain.ErpB2bPurchaseOrderDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2023-06-25
 */
public interface ErpB2bPurchaseOrderDetailMapper extends BaseMapper<ErpB2bPurchaseOrderDetail> {

    List<ErpB2bPurchaseOrderDetailModel> getDetailByPurchaseId(@Param("id") Long id);

    List<ErpB2bPurchaseOrderDetail> getPurchaseDetail(@Param("id") Long id);

    PurchaseDtlPriceQuery getMinAndMAXPurchasePrice(@Param("productId") Long productId, @Param("skuId") Long skuId);


    Map<String,Object> getNewPurchasePrice(@Param("productId") Long productId, @Param("skuId") Long skuId);

    /**
     * 获取所有商品的采购记录 包括单品和复合商品
     * @param purchaseOrderDetail
     * @return
     */
    List<ErpB2bPurchaseOrderDetailModel> getAllPurchaseRecode(ErpPurchaseOrderDetailModel purchaseOrderDetail);
}
