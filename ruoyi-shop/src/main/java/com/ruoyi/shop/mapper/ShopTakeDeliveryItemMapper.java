package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpTakeDeliveryItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-05-29
 */
public interface ShopTakeDeliveryItemMapper extends BaseMapper<ErpTakeDeliveryItem> {

    List<ErpTakeDeliveryItem> getList(@Param("orderId") Long orderId);

    List<ErpTakeDeliveryItem> getPickList(@Param("orderId") Long orderId, @Param("pickUpId") Long pickUpId);

    List<ErpTakeDeliveryItem> getRecordItemList(@Param("id") Long id);

    Integer getTakeCount(@Param("orderId") Long orderId);

    Integer getCount(@Param("id") Long id);

    List<ErpTakeDeliveryItem> getSuccessItemList(@Param("orderId") Long id);

    ErpTakeDeliveryItem getSuccessItemByItemId(@Param("orderId") Long id, @Param("orderItemId") Long orderItemId);

    List<ErpTakeDeliveryItem> getStockOutList(@Param("orderId") Long orderId);

    List<ErpTakeDeliveryItem> getWaitList(Long orderId);

    void updateByPickUpId(@Param("pickUpId")Long id, @Param("status") Integer status);

    List<ErpTakeDeliveryItem> getListByPickUpId(@Param("pickUpId") Long pickUpId);

    List<ErpTakeDeliveryItem> getRecordItemListSub(@Param("id") Long id, @Param("warehouseId")Integer warehouseId, @Param("warehouseSubId")Integer warehouseSubId);

    List<ErpTakeDeliveryItem> getOrderItemByOrderId(Long id);
}
