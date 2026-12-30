package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpShopBondedWarehouse;

public interface IErpShopBondedWarehouseService extends IService<ErpShopBondedWarehouse> {
    ErpShopBondedWarehouse getOneByProductId(Long productId);
}
