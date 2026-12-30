package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOrderWarehouseProducts;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * ShopOrderWarehouseProductsMapper接口
 *
 * @author ruoyi
 * @date 2021-09-16
 */
public interface ShopOrderWarehouseProductsMapper extends BaseMapper<ShopOrderWarehouseProducts> {

    Integer saveOrderWarehouseProducts(@Param("orderId") Long orderId, @Param("warehouseProductsId") Long warehouseProductsId, @Param("orderItemId") Long orderItemId);

    List<ShopOrderWarehouseProducts> getListByOrderItemIdAndStatus(@Param("orderItemId") Long orderItemId,@Param("status") Integer status);

    List<ShopOrderWarehouseProducts> getListAndRfidByOrderItemId(@Param("orderItemId") Long orderItemId);

    List<ShopOrderWarehouseProducts> getListByOrderItemIdWithNoRefundTwo(Long orderItemId);

    List<ShopOrderWarehouseProducts> getOrderRfidListByOrderItemId(Long orderItemId);
}
