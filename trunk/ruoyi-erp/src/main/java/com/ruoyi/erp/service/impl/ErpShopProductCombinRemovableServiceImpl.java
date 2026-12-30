package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.mapper.ErpShopProductCombinRemovableMapper;
import com.ruoyi.erp.service.IErpShopProductCombinRemovableService;
import com.ruoyi.model.domain.ErpShopProductCombinRemovable;
import org.springframework.stereotype.Service;

@Service
public class ErpShopProductCombinRemovableServiceImpl extends ServiceImpl<ErpShopProductCombinRemovableMapper, ErpShopProductCombinRemovable> implements IErpShopProductCombinRemovableService {

    @Override
    public ErpShopProductCombinRemovable getByMainProduct(Long productId) {
        LambdaQueryWrapper<ErpShopProductCombinRemovable> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpShopProductCombinRemovable::getProductMainId, productId);
        lqw.eq(ErpShopProductCombinRemovable::getDeleteStatus, 0);
        return this.getOne(lqw);
    }
}
