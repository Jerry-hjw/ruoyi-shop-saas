package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpShopOverseasWarehouse;

public interface IErpShopOverseasWarehouseService extends IService<ErpShopOverseasWarehouse> {
    ErpShopOverseasWarehouse getOneByProductId(Long productId);
}
