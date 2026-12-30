package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopActivitySkuWarehouseProducts;
import com.ruoyi.shop.mapper.ShopActivitySkuWarehouseProductsMapper;
import com.ruoyi.shop.service.IShopActivitySkuWarehouseProductsService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 精选活动关联rfid表Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@Service
public class ShopActivitySkuWarehouseProductsServiceImpl extends ServiceImpl<ShopActivitySkuWarehouseProductsMapper, ShopActivitySkuWarehouseProducts> implements IShopActivitySkuWarehouseProductsService {


//    @Autowired
//    private IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;

    @Override
    public List<ShopActivitySkuWarehouseProducts> getListByActivityId(Long activitySkuId) {
        LambdaQueryWrapper<ShopActivitySkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopActivitySkuWarehouseProducts::getActivitySkuId, activitySkuId);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopActivitySkuWarehouseProducts> getNoOrderListByActivityId(Long activitySkuId) {

        return baseMapper.getNoOrderListByActivityId(activitySkuId);
    }

    @Override
    public List<ShopActivitySkuWarehouseProducts> getListByWarehouseProductId(Long warehouseProductId) {
        LambdaQueryWrapper<ShopActivitySkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopActivitySkuWarehouseProducts::getWarehouseProductsId, warehouseProductId);
        return this.list(queryWrapper);
    }

    @Override
    public boolean deleteByActivityId(Long activitySkuId) {
        LambdaQueryWrapper<ShopActivitySkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopActivitySkuWarehouseProducts::getActivitySkuId, activitySkuId);
        return this.remove(queryWrapper);
    }

    @Override
    public boolean deleteByWarehouseProductsId(Long warehouseProductsId) {
        LambdaQueryWrapper<ShopActivitySkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopActivitySkuWarehouseProducts::getWarehouseProductsId, warehouseProductsId);
        return this.remove(queryWrapper);
    }

    @Override
    public boolean updateRfid(Long oldWarehouseProductsId, Long newWarehouseProductsId) {
        LambdaQueryWrapper<ShopActivitySkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopActivitySkuWarehouseProducts::getWarehouseProductsId, oldWarehouseProductsId);
        ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts = new ShopActivitySkuWarehouseProducts();
        shopActivitySkuWarehouseProducts.setWarehouseProductsId(newWarehouseProductsId);
        return this.update(shopActivitySkuWarehouseProducts, queryWrapper);
    }

    @Override
    public ShopActivitySkuWarehouseProducts getByWarehouseProductsId(Long warehouseProductsId, Integer status) {
        LambdaQueryWrapper<ShopActivitySkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopActivitySkuWarehouseProducts::getWarehouseProductsId, warehouseProductsId);
        queryWrapper.eq(ShopActivitySkuWarehouseProducts::getStatus, status);
        return this.getOne(queryWrapper);
    }
}
