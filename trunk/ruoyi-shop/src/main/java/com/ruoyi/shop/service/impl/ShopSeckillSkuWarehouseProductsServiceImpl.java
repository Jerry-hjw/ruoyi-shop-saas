package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopSeckillSkuWarehouseProducts;
import com.ruoyi.shop.mapper.ShopSeckillSkuWarehouseProductsMapper;
import com.ruoyi.shop.service.IShopSeckillSkuWarehouseProductsService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 秒杀活动关联rfid表Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@Service
public class ShopSeckillSkuWarehouseProductsServiceImpl extends ServiceImpl<ShopSeckillSkuWarehouseProductsMapper, ShopSeckillSkuWarehouseProducts> implements IShopSeckillSkuWarehouseProductsService {


//    @Autowired
//    private IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;

    @Override
    public List<ShopSeckillSkuWarehouseProducts> getListByActivityId(Long activitySkuId) {
        LambdaQueryWrapper<ShopSeckillSkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSeckillSkuWarehouseProducts::getSeckillActivityTimeSkuId, activitySkuId);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopSeckillSkuWarehouseProducts> getNoOrderListByActivityId(Long activitySkuId) {
        return baseMapper.getNoOrderListByActivityId(activitySkuId);
    }

    @Override
    public List<ShopSeckillSkuWarehouseProducts> getListByWarehouseProductId(Long warehouseProductId) {
        LambdaQueryWrapper<ShopSeckillSkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSeckillSkuWarehouseProducts::getWarehouseProductsId, warehouseProductId);
        return this.list(queryWrapper);
    }

    @Override
    public boolean deleteByActivityId(Long activitySkuId) {
        LambdaQueryWrapper<ShopSeckillSkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSeckillSkuWarehouseProducts::getSeckillActivityTimeSkuId, activitySkuId);
        return this.remove(queryWrapper);
    }

    @Override
    public boolean deleteByWarehouseProductsId(Long warehouseProductsId) {
        LambdaQueryWrapper<ShopSeckillSkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSeckillSkuWarehouseProducts::getWarehouseProductsId, warehouseProductsId);
        return this.remove(queryWrapper);
    }

    @Override
    public boolean updateRfid(Long oldWarehouseProductsId, Long newWarehouseProductsId) {
        LambdaQueryWrapper<ShopSeckillSkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSeckillSkuWarehouseProducts::getWarehouseProductsId, oldWarehouseProductsId);
        ShopSeckillSkuWarehouseProducts shopSeckillSkuWarehouseProducts = new ShopSeckillSkuWarehouseProducts();
        shopSeckillSkuWarehouseProducts.setWarehouseProductsId(newWarehouseProductsId);
        return this.update(shopSeckillSkuWarehouseProducts, queryWrapper);
    }

    @Override
    public ShopSeckillSkuWarehouseProducts getByWarehouseProductsId(Long warehouseProductsId, Integer status) {
        LambdaQueryWrapper<ShopSeckillSkuWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSeckillSkuWarehouseProducts::getWarehouseProductsId, warehouseProductsId);
        queryWrapper.eq(ShopSeckillSkuWarehouseProducts::getStatus, status);
        return this.getOne(queryWrapper);
    }
}
