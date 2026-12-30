package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpPurchaseOrder;
import com.ruoyi.model.ErpPurchaseOrderDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【采购单】Mapper接口
 *
 * @author ruoyi
 * @date 2021-10-28
 */
public interface ErpPurchaseOrderMapper extends BaseMapper<ErpPurchaseOrder> {

    List<ErpPurchaseOrderDetailModel> getDetailModel(Long id);

    String getTxCurrencyNameByCode(String currencyCode);

    Integer checkProductExist(Long productId);

    Long getPurchaseQty(@Param("erpPurchaseOrderStatus") Integer erpPurchaseOrderStatus, @Param("erpPurchaseOrderDeliveryStatus") Integer erpPurchaseOrderDeliveryStatus, @Param("productId") Long productId, @Param("skuId") Long skuId);

}
