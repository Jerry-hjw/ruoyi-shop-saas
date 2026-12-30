package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.mapper.ErpShopProductAttributeValueMapper;
import com.ruoyi.erp.service.IErpShopProductAttributeValueService;
import com.ruoyi.model.domain.ErpShopProductAttributeValue;
import org.springframework.stereotype.Service;

@Service
public class ErpShopProductAttributeValueServiceImpl extends ServiceImpl<ErpShopProductAttributeValueMapper, ErpShopProductAttributeValue> implements IErpShopProductAttributeValueService {

    @Override
    public ErpShopProductAttributeValue getOneAttribute(Long productWarehouseId, Integer warehouseType, Long productAttributeId) {
        LambdaQueryWrapper<ErpShopProductAttributeValue> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpShopProductAttributeValue::getProductWarehouseId, productWarehouseId);
        queryWrapper.eq(ErpShopProductAttributeValue::getWarehouseType, warehouseType);
        queryWrapper.eq(ErpShopProductAttributeValue::getProductAttributeId, productAttributeId);
        return this.getOne(queryWrapper);
    }

}
