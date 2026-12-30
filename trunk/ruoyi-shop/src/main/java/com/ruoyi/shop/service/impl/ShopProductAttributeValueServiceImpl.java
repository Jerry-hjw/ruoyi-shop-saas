package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.mapper.ShopProductAttributeValueMapper;
import com.ruoyi.shop.model.ShopProductAttributeValueExample;
import com.ruoyi.shop.service.IShopProductAttributeValueService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 存储产品参数信息的Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Service
public class ShopProductAttributeValueServiceImpl extends ServiceImpl<ShopProductAttributeValueMapper, ShopProductAttributeValue> implements IShopProductAttributeValueService {

    @Override
    public boolean saveList(Long productId, Long productWarehouseId, Integer warehouseType, List<ShopProductAttributeValue> shopProductAttributeValueList) {
        for (ShopProductAttributeValue shopProductAttributeValue : shopProductAttributeValueList) {
            shopProductAttributeValue.setProductId(productId);
            shopProductAttributeValue.setProductWarehouseId(productWarehouseId);
            shopProductAttributeValue.setWarehouseType(warehouseType);
        }
        return this.saveBatch(shopProductAttributeValueList);
    }

    @Override
    public List<ShopProductAttributeValue> getListByProductWarehouseId(Long productWarehoustId, Integer warehouseType) {
        LambdaQueryWrapper<ShopProductAttributeValue> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopProductAttributeValue::getProductWarehouseId, productWarehoustId);
        queryWrapper.eq(ShopProductAttributeValue::getWarehouseType, warehouseType);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopProductAttributeValue> getListByProductId(Long productId, Integer warehouseType) {
        LambdaQueryWrapper<ShopProductAttributeValue> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopProductAttributeValue::getProductId, productId);
        queryWrapper.eq(ShopProductAttributeValue::getWarehouseType, warehouseType);
        return this.list(queryWrapper);
    }

    @Override
    public List<String> getValueListByProductAttributeId(Long productAttributeId) {
        return baseMapper.getValueListByProductAttributeId(productAttributeId);
    }

    @Override
    public int deleteByExample(ShopProductAttributeValueExample example) {
        return baseMapper.deleteByExample(example);
    }

    @Override
    public ShopProductAttributeValue getOneAttribute(Long productWarehouseId, Integer warehouseType, Long productAttributeId) {
        LambdaQueryWrapper<ShopProductAttributeValue> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopProductAttributeValue::getProductWarehouseId, productWarehouseId);
        queryWrapper.eq(ShopProductAttributeValue::getWarehouseType, warehouseType);
        queryWrapper.eq(ShopProductAttributeValue::getProductAttributeId, productAttributeId);
        return this.getOne(queryWrapper);
    }

}
