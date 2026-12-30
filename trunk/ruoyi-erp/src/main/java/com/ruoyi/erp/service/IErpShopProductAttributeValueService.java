package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpShopProductAttributeValue;

public interface IErpShopProductAttributeValueService extends IService<ErpShopProductAttributeValue> {
    ErpShopProductAttributeValue getOneAttribute(Long productWarehouseId, Integer warehouseType, Long productAttributeId);
}
