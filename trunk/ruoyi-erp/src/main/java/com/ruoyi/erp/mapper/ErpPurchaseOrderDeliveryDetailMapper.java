package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpPurchaseOrderDeliveryDetail;
import com.ruoyi.model.ErpPurchaseOrderDeliveryDetailModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购单送货单明细Mapper接口
 *
 * @author ruoyi
 * @date 2022-08-17
 */
public interface ErpPurchaseOrderDeliveryDetailMapper extends BaseMapper<ErpPurchaseOrderDeliveryDetail> {

    List<ErpPurchaseOrderDeliveryDetailModel> getDeliveryList(@Param("purchaseDeliveryId") Long purchaseDeliveryId);
}
