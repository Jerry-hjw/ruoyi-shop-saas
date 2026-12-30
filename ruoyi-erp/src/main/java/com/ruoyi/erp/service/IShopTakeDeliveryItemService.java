package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpTakeDeliveryItem;

import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-05-29
 */
public interface IShopTakeDeliveryItemService extends IService<ErpTakeDeliveryItem> {

    List<ErpTakeDeliveryItem> getList(Long orderId);

    List<ErpTakeDeliveryItem> getPickList(Long orderId, Long pickUpId);

    List<ErpTakeDeliveryItem> getRecordItemList(Long id);

    List<ErpTakeDeliveryItem> getRecordItemListSub(Long id, Integer warehouseId, Integer warehouseSubId);

    Integer getTakeCount(Long orderId);

    Integer getCount(Long id);

    List<ErpTakeDeliveryItem> getSuccessItemList(Long id);

    List<ErpTakeDeliveryItem> getStockOutList(Long orderId);

    /**
     * 通过orderId获取所有待提货的提货商品
     *
     * @return
     */
    List<ErpTakeDeliveryItem> getWaitList(Long orderId);

    void updateByPickUpId(Long id, Integer status);

    ErpTakeDeliveryItem getSuccessItemByItemId(Long id, Long orderItemId);

    List<ErpTakeDeliveryItem> getListByPickUpId(Long pickUpId);

    List<ErpTakeDeliveryItem> getNewRecordItemList(List<ErpTakeDeliveryItem> deliveryItemList);

    List<ErpTakeDeliveryItem> getOrderItemByOrderId(Long id);
}
