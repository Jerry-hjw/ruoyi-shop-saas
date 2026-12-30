package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopDomesticWarehouse;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.mapper.ShopDomesticWarehouseMapper;
import com.ruoyi.shop.model.ShopWarehouseProductModel;
import com.ruoyi.shop.service.IShopDomesticWarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品国内仓管理Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopDomesticWarehouseServiceImpl extends ServiceImpl<ShopDomesticWarehouseMapper, ShopDomesticWarehouse> implements IShopDomesticWarehouseService {


    @Override
    public ShopDomesticWarehouse getOneByProductId(Long productId) {
        LambdaQueryWrapper<ShopDomesticWarehouse> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopDomesticWarehouse::getProductId, productId);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ShopWarehouseProductModel> getShopWarehouseProductList(Boolean isSortByPriceAsc, Boolean isSortBySales, Integer pageSize, Integer currentPage) {
        if (StringUtils.isNotNull(pageSize) && StringUtils.isNotNull(currentPage)) {
            PageHelper.startPage(currentPage, pageSize);
        }
        return this.baseMapper.selectShopProductList(isSortByPriceAsc, isSortBySales);
    }

    @Override
    public Long getCountShopProductList() {
        return this.baseMapper.countShopProductList();
    }

    @Override
    public boolean updateShowPriceId(Long id, Long showPriceSkuId) {
        return baseMapper.updateShowPriceId(id, showPriceSkuId) > 0;
    }

    @Override
    public boolean updateByProductId(ShopSuperWarehouse shopSuperWarehouse) {
        return baseMapper.updateByProductId(shopSuperWarehouse) > 0;
    }

    @Override
    public boolean addSale(Long id, Long count) {
        return baseMapper.addSale(id, count) > 0;
    }

}
