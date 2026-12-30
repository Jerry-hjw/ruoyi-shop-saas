package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.erp.form.AreaAndPhone;
import com.ruoyi.erp.form.ErpStockOutQueryForm;
import com.ruoyi.model.DeliveryModel;
import com.ruoyi.model.ShopOrderDeliveryItemModel;
import com.ruoyi.model.StockOutModel;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


/**
 * 【请填写功能名称】Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-12
 */
public interface ErpStockOutMapper extends BaseMapper<ErpStockOut> {

    List<StockOutModel> selectStockOut(StockOutModel queryModel);

    int updateShopOrderDeliverStatus(@Param("orderDeliveryId") Long orderDeliveryId, @Param("status") Integer status,
                                     @Param("operatingTime") Date operatingTime);

    int updateShopOrderStatus(@Param("orderSn") String orderSn, @Param("status") Integer status);

    /**
     * update shop_order status , warehouse_sub_id by orderSn
     *
     * @param orderSn
     * @param status
     * @return
     */
    int updateShopOrderStatusWarehouseSubId(@Param("orderSn") String orderSn, @Param("status") Integer status, @Param("warehouseSubId") Long warehouseSubId);

    int updateShopOrderDeliveryByDeliveryId(@Param("orderDeliveryId") Long orderDeliveryId, @Param("wayBillNumber") String wayBillNumber);

    String getShopOrderDeliveryWayBillNumber(@Param("orderDeliveryId") Long orderDeliveryId);

    int getShopOrderDeilveryStatus(@Param("orderDeliveryId") Long orderDeliveryId);

    /**
     * 获取提货状态
     *
     * @param takeDeliveryId
     * @return
     */
    int getShopTakeDeilveryStatus(@Param("takeDeliveryId") Long takeDeliveryId);

    int updateShopTakeDeliveryStockOutStatus(@Param("takeDeliveryId") Long takeDeliveryId, @Param("stockOutStatus") Integer stockOutStatus);

    int updateShopTakeDeliveryItemStockOutStatus(@Param("takeDeliveryId") Long takeDeliveryId, @Param("stockOutStatus") Integer stockOutStatus);

    List<StockOutModel> selectStockOutForPos(ErpStockOutQueryForm queryForm);

    List<StockOutModel> getB2bOrderStockOutList(StockOutModel queryModel);

    List<ErpStockOut> getBytakeOrderId(@Param("orderId") Long orderId, @Param("status") Integer status);

    AreaAndPhone getMemberPhone(@Param("ordersn") String ordersn);

    /**
     * 更新国内发货单中商品的已出仓数和待出仓数 (shop_order_delivery_item)
     * @param outQty          出仓数量
     * @return
     */
    int updateShopOrderDeliveryItem(@Param("itemId") Long itemId,@Param("toOutQty") Integer toOutQty, @Param("outQty") Integer outQty);

    /**
     * 检查 送货单是否已全部出完仓
     *
     * @param orderDeliveryId
     * @return
     */
    List<Long> checkOrderDeliveryIsAllOut(@Param("orderDeliveryId") Long orderDeliveryId);

    boolean updateStockOutByOrderId(@Param("deliveryId") Long deliveryId, @Param("status") Integer status, @Param("newStatus") Integer newStatus);

    boolean cancelStockOutByOrderId(@Param("deliveryId") Long deliveryId);

    Integer getOutedProductCount(@Param("orderDeliveryId") Long orderDeliveryId);

    List<ShopOrderDeliveryItemModel> getOrderDeliveryItemByOrderDeliveryId(@Param("orderDeliveryId") Long orderDeliveryId);


    DeliveryModel getWayBillInfo(Long orderDeliveryId);
}
