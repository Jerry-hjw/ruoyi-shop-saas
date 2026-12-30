package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.InnerSaleProductModel;
import com.ruoyi.model.domain.ErpShopProduct;

public interface IErpShopProductService extends IService<ErpShopProduct> {

    InnerSaleProductModel getInnerProduct(Long productId);

}
