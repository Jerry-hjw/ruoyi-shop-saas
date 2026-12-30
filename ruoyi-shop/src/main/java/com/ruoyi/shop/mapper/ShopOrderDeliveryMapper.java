package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOrderDelivery;
import com.ruoyi.shop.model.ShopOrderDeliveryDetail;
import com.ruoyi.shop.model.WarehouseDeliveryReportModel;
import com.ruoyi.shop.model.ex.ShopOrderDeliveryExModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 发货Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-06
 */
public interface ShopOrderDeliveryMapper extends BaseMapper<ShopOrderDelivery> {
 List<ShopOrderDelivery> getByOrderId(@Param("orderId") Long orderId);

 Long getByOrderIdForInt(@Param("orderId") Long orderId);

 List<ShopOrderDelivery> getByRefunId(@Param("refunId") Long id);

 ShopOrderDeliveryDetail getDetail(@Param("id") Long id);

 List<ShopOrderDeliveryExModel> getShopOrderDeliveryExModel(@Param("w") WarehouseDeliveryReportModel warehouseDeliveryReportModel);

 List<ShopOrderDeliveryDetail> getByDeliVeryStatus(Integer status);

}
