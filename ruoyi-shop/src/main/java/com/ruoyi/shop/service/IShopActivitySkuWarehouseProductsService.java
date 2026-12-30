package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopActivitySkuWarehouseProducts;

import java.util.List;

/**
 * 精选活动关联rfid表Service接口
 *
 * @author ruoyi
 * @date 2021-09-16
 */
public interface IShopActivitySkuWarehouseProductsService extends IService<ShopActivitySkuWarehouseProducts> {

    List<ShopActivitySkuWarehouseProducts> getListByActivityId(Long activitySkuId);

    /**
     * 获取未生成订单的活动商品
     * @param activitySkuId
     * @return
     */
    List<ShopActivitySkuWarehouseProducts> getNoOrderListByActivityId(Long activitySkuId);

    List<ShopActivitySkuWarehouseProducts> getListByWarehouseProductId(Long warehouseProductId);

    boolean deleteByActivityId(Long activitySkuId);

    boolean deleteByWarehouseProductsId(Long warehouseProductsId);

    boolean updateRfid(Long oldWarehouseProductsId,Long newWarehouseProductsId);

    ShopActivitySkuWarehouseProducts getByWarehouseProductsId(Long warehouseProductsId, Integer status);

}
