package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpTakeDeliveryItem;
import com.ruoyi.erp.service.IShopTakeDeliveryItemService;
import com.ruoyi.shop.mapper.ShopTakeDeliveryItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-05-29
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopTakeDeliveryItemServiceImpl extends ServiceImpl<ShopTakeDeliveryItemMapper, ErpTakeDeliveryItem> implements IShopTakeDeliveryItemService {

    private final ShopTakeDeliveryItemMapper shopTakeDeliveryItemMapper;

    @Override
    public List<ErpTakeDeliveryItem> getList(Long orderId) {
        return shopTakeDeliveryItemMapper.getList(orderId);
    }

    @Override
    public List<ErpTakeDeliveryItem> getPickList(Long orderId, Long pickUpId) {
        return shopTakeDeliveryItemMapper.getPickList(orderId, pickUpId);
    }

    @Override
    public List<ErpTakeDeliveryItem> getRecordItemList(Long id) {
        return shopTakeDeliveryItemMapper.getRecordItemList(id);
    }

    @Override
    public List<ErpTakeDeliveryItem> getRecordItemListSub(Long id, Integer warehouseId, Integer warehouseSubId) {
        return shopTakeDeliveryItemMapper.getRecordItemListSub(id, warehouseId, warehouseSubId);
    }

    @Override
    public Integer getTakeCount(Long orderId) {
        return shopTakeDeliveryItemMapper.getTakeCount(orderId);
    }

    @Override
    public Integer getCount(Long id) {
        return shopTakeDeliveryItemMapper.getCount(id);
    }

    @Override
    public List<ErpTakeDeliveryItem> getSuccessItemList(Long id) {
        return shopTakeDeliveryItemMapper.getSuccessItemList(id);
    }

    @Override
    public List<ErpTakeDeliveryItem> getStockOutList(Long orderId) {
        return shopTakeDeliveryItemMapper.getStockOutList(orderId);
    }

    @Override
    public List<ErpTakeDeliveryItem> getWaitList(Long orderId) {
        return shopTakeDeliveryItemMapper.getWaitList(orderId);
    }

    @Override
    public void updateByPickUpId(Long id, Integer status) {
        shopTakeDeliveryItemMapper.updateByPickUpId(id, status);
    }

    @Override
    public ErpTakeDeliveryItem getSuccessItemByItemId(Long id, Long orderItemId) {
        return shopTakeDeliveryItemMapper.getSuccessItemByItemId(id, orderItemId);
    }

    @Override
    public List<ErpTakeDeliveryItem> getListByPickUpId(Long pickUpId) {
        return shopTakeDeliveryItemMapper.getListByPickUpId(pickUpId);
    }

    @Override
    public List<ErpTakeDeliveryItem> getNewRecordItemList(List<ErpTakeDeliveryItem> deliveryItemList) {
        List<ErpTakeDeliveryItem> erpTakeDeliveryItemList=new ArrayList<>();
        for (ErpTakeDeliveryItem erpTakeDeliveryItem : deliveryItemList) {
            if (erpTakeDeliveryItem.getTakeCount()<=erpTakeDeliveryItem.getOutQty()){
                continue;
            }
            int lockQty=erpTakeDeliveryItem.getLockQty()==null?0:erpTakeDeliveryItem.getLockQty();
            int stockQty=erpTakeDeliveryItem.getStockQty()==null?0:erpTakeDeliveryItem.getStockQty();

            if (lockQty+stockQty<=0){
                continue;
            }
            erpTakeDeliveryItemList.add(erpTakeDeliveryItem);
        }
        return erpTakeDeliveryItemList;

//        Map<String, ErpTakeDeliveryItem> map = new HashMap<>(deliveryItemList.size());
//        for (ErpTakeDeliveryItem deliveryItem : deliveryItemList) {
//            String key = __REDACTED_SECRET__), deliveryItem.getProductSkuId());
//            if (map.containsKey(key)) {
//                ErpTakeDeliveryItem erpTakeDeliveryItem = map.get(key);
//                erpTakeDeliveryItem.setTakeCount(erpTakeDeliveryItem.getTakeCount() + deliveryItem.getTakeCount());
//                map.put(key, erpTakeDeliveryItem);
//            } else {
//                map.put(key, deliveryItem);
//            }
//        }
//        return new ArrayList<>(map.values());

    }

    @Override
    public List<ErpTakeDeliveryItem> getOrderItemByOrderId(Long id) {
        return baseMapper.getOrderItemByOrderId(id);
    }

//    private String getMapKey(Long productId, Long skuStockId) {
//        return productId + "_" + (skuStockId == null ? "null" : skuStockId);
//    }
}
