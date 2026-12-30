package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.InnerSaleProductModel;
import com.ruoyi.model.domain.ErpShopProduct;
import com.ruoyi.erp.mapper.ErpShopProductMapper;
import com.ruoyi.erp.service.IErpShopProductService;
import org.springframework.stereotype.Service;

@Service
public class ErpShopProductService extends ServiceImpl<ErpShopProductMapper, ErpShopProduct> implements IErpShopProductService {
    @Override
    public InnerSaleProductModel getInnerProduct(Long productId) {
        return baseMapper.getInnerProduct(productId);
    }
}
