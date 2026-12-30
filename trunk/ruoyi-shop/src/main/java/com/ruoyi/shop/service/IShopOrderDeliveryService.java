package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopOrderDelivery;
import com.ruoyi.shop.model.ShopOrderDeliveryDetail;
import com.ruoyi.shop.model.WarehouseDeliveryReportModel;
import com.ruoyi.shop.model.ex.ShopOrderDeliveryExModel;

import java.util.List;

/**
 * 发货Service接口
 *
 * @author ruoyi
 * @date 2021-04-06
 */
public interface IShopOrderDeliveryService extends IService<ShopOrderDelivery> {
    List<ShopOrderDelivery> getByOrderId(Long orderId);

    Long getByOrderIdForInt(Long orderId);

    List<ShopOrderDelivery> getByRefunId(Long id);

    ShopOrderDeliveryDetail detail(Long id);

    List<ShopOrderDeliveryExModel> getShopOrderDeliveryExModel(WarehouseDeliveryReportModel warehouseDeliveryReportModel);

    List<ShopOrderDeliveryDetail> getByDeliVeryStatus(Integer status);

    List<String> getWayBillInfoByOrderId(Long id);
}
