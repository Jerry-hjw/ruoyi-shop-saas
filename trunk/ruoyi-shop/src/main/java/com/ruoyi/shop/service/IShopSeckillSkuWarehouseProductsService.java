package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopSeckillSkuWarehouseProducts;

import java.util.List;

/**
 * 秒杀活动关联rfid表Service接口
 *
 * @author ruoyi
 * @date 2021-09-16
 */
public interface IShopSeckillSkuWarehouseProductsService extends IService<ShopSeckillSkuWarehouseProducts> {

    List<ShopSeckillSkuWarehouseProducts> getListByActivityId(Long activitySkuId);

    /**
     * 获取未生成订单的活动商品
     * @param activitySkuId
     * @return
     */
    List<ShopSeckillSkuWarehouseProducts> getNoOrderListByActivityId(Long activitySkuId);

    List<ShopSeckillSkuWarehouseProducts> getListByWarehouseProductId(Long warehouseProductId);

    boolean deleteByActivityId(Long activitySkuId);

    boolean deleteByWarehouseProductsId(Long warehouseProductsId);

    boolean updateRfid(Long oldWarehouseProductsId,Long newWarehouseProductsId);

    ShopSeckillSkuWarehouseProducts getByWarehouseProductsId(Long warehouseProductsId, Integer status);

}
