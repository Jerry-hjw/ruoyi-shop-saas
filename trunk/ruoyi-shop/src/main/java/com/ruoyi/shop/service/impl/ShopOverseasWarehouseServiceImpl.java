package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopOverseasWarehouse;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.mapper.ShopOverseasWarehouseMapper;
import com.ruoyi.shop.model.ShopWarehouseProductModel;
import com.ruoyi.shop.service.IShopOverseasWarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品海外仓管理Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopOverseasWarehouseServiceImpl extends ServiceImpl<ShopOverseasWarehouseMapper, ShopOverseasWarehouse> implements IShopOverseasWarehouseService {

    private final ShopOverseasWarehouseMapper shopOverseasWarehouseMapper;

    @Override
    public ShopOverseasWarehouse getOneByProductId(Long productId) {
        LambdaQueryWrapper<ShopOverseasWarehouse> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOverseasWarehouse::getProductId, productId);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ShopWarehouseProductModel> getShopWarehouseProductList(Boolean isSortByPriceAsc, Boolean isSortBySales, Integer pageSize, Integer currentPage) {
        if (StringUtils.isNotNull(pageSize) && StringUtils.isNotNull(currentPage)) {
            PageHelper.startPage(currentPage, pageSize);
        }
        return this.shopOverseasWarehouseMapper.selectShopProductList(isSortByPriceAsc, isSortBySales);
    }

    @Override
    public Long getCountShopProductList() {
        return this.shopOverseasWarehouseMapper.countShopProductList();
    }

    @Override
    public boolean updateShowPriceId(Long id, Long showPriceSkuId) {
        return shopOverseasWarehouseMapper.updateShowPriceId(id, showPriceSkuId) > 0;
    }

    @Override
    public boolean updateByProductId(ShopSuperWarehouse shopSuperWarehouse) {
        return shopOverseasWarehouseMapper.updateByProductId(shopSuperWarehouse) > 0;
    }

    @Override
    public boolean addSale(Long id, Long count) {
        return shopOverseasWarehouseMapper.addSale(id, count) > 0;
    }

}
