package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopBondedWarehouse;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.mapper.ShopBondedWarehouseMapper;
import com.ruoyi.shop.model.ShopWarehouseProductModel;
import com.ruoyi.shop.service.IShopBondedWarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品保税仓管理Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopBondedWarehouseServiceImpl extends ServiceImpl<ShopBondedWarehouseMapper, ShopBondedWarehouse> implements IShopBondedWarehouseService {

    private final ShopBondedWarehouseMapper shopBondedWarehouseMapper;

    @Override
    public ShopBondedWarehouse getOneByProductId(Long productId) {
        LambdaQueryWrapper<ShopBondedWarehouse> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopBondedWarehouse::getProductId, productId);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ShopWarehouseProductModel> getShopWarehouseProductList(Boolean isSortByPriceAsc, Boolean isSortBySales, Integer pageSize, Integer currentPage) {
        if (StringUtils.isNotNull(pageSize) && StringUtils.isNotNull(currentPage)) {
            PageHelper.startPage(currentPage, pageSize);
        }
        return this.shopBondedWarehouseMapper.selectShopProductList(isSortByPriceAsc, isSortBySales);
    }

    @Override
    public Long getCountShopProductList() {
        return this.shopBondedWarehouseMapper.countShopProductList();
    }

    @Override
    public boolean updateShowPriceId(Long id, Long showPriceSkuId) {
        return shopBondedWarehouseMapper.updateShowPriceId(id, showPriceSkuId) > 0;
    }

    @Override
    public boolean updateByProductId(ShopSuperWarehouse shopSuperWarehouse) {
        return shopBondedWarehouseMapper.updateByProductId(shopSuperWarehouse) > 0;
    }

    @Override
    public boolean addSale(Long id, Long count) {
        return shopBondedWarehouseMapper.addSale(id, count) > 0;
    }


}
