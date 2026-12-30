package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductAssociation;
import com.ruoyi.shop.mapper.ShopProductAssociationMapper;
import com.ruoyi.shop.service.IShopProductAssociationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品与商品关联表Service业务层处理
 *
 * @author ruoyi
 * @date 2022-02-10
 */
@Service
public class ShopProductAssociationServiceImpl extends ServiceImpl<ShopProductAssociationMapper, ShopProductAssociation> implements IShopProductAssociationService {

    @Override
    public List<ShopProduct> getProductByMainId(Long productId, Integer warehouseType) {
        return baseMapper.getProductByMainId(productId, warehouseType);
    }

    @Override
    public boolean deleteByMainId(Long productId, Integer warehouseType) {
        LambdaQueryWrapper<ShopProductAssociation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopProductAssociation::getProductId, productId);
        if (warehouseType != null) {
            queryWrapper.eq(ShopProductAssociation::getWarehouseType, warehouseType);
        }
        return this.remove(queryWrapper);
    }
}
