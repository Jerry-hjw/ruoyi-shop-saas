package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOrderWarehouseProducts;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ShopOrderWarehouseProductsService接口
 *
 * @author ruoyi
 * @date 2021-09-16
 */
public interface IShopOrderWarehouseProductsService extends IService<ShopOrderWarehouseProducts> {

    //查询rfid表有没有绑定订单
    boolean checkWarehouseProducts(Long warehouseProductsId);

    ShopOrderWarehouseProducts getByWarehouseProductsId(Long warehouseProductsId);

    /**
     * 找到未退货的对应RFID 记录 shop_order_warehouse_products.is_refund = 0
     * @param warehouseProductsId
     * @return
     */
    ShopOrderWarehouseProducts getByWarehouseProductsIdWithNoRefund(Long warehouseProductsId);

    List<ShopOrderWarehouseProducts> getListAndRfidByOrderItemId(Long orderItemId);
    //通过orderId查询
    List<ShopOrderWarehouseProducts> getListByOrderItemId(Long orderItemId);

    List<ShopOrderWarehouseProducts> getListByOrderItemIdWithNoRefund(Long orderItemId) ;

    List<ShopOrderWarehouseProducts> getListByOrderItemIdWithNoRefundTwo(Long orderItemId) ;

    List<ShopOrderWarehouseProducts> getOrderRfidListByOrderItemId(Long orderItemId) ;

    List<ShopOrderWarehouseProducts> getListByOrderItemIdAndStatus(Long orderItemId,Integer status);

    boolean updateRfid(Long oldWarehouseProductsId,Long newWarehouseProductsId);

    boolean saveOrderWarehouseProducts(Long orderId, Long warehouseProductsId, Long orderItemId);

    @Transactional
    void setOrderWarehouse();

}
