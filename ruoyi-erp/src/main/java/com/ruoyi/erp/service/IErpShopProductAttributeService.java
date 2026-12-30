package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpShopProductAttribute;

public interface IErpShopProductAttributeService extends IService<ErpShopProductAttribute> {
    ErpShopProductAttribute getByNameAndType(Long pacID, String name, Integer type);
}
