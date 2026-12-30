package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpShopDomesticWarehouse;

public interface IErpShopDomesticWarehouseService extends IService<ErpShopDomesticWarehouse> {
    ErpShopDomesticWarehouse getOneByProductId(Long productId);
}
