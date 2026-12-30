package com.ruoyi.shop.service;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopCartItem;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.*;
import com.ruoyi.shop.model.ex.ShopOrderExModel;
import com.ruoyi.shop.model.ex.ShopOrderProductExModel;
import com.ruoyi.shop.model.order.GetOrderStatusNumByMemberModel;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import com.ruoyi.shop.model.order.ShopOrderItemModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 订单Service接口
 *
 * @author ruoyi
 * @date 2021-02-22
 */
public interface IShopOrderService extends IService<ShopOrder> {

    void resetRefundType(ShopOrder order);

    /**
     * 批量发货
     */
    @Transactional
    int delivery(List<ShopOrderDeliveryParam> deliveryParamList);

    /**
     * 批量关闭订单
     */
    @Transactional
    int close(List<Long> ids, String note);

    /**
     * 批量删除订单
     */
    int delete(List<Long> ids);

    /**
     * 获取指定订单详情
     */
    ShopOrderDetail detail(Long id);

    ShopOrderDetail detailByIdAndWarehouseSubId(Long id,Long warehouseSubId);

    /**
     * H5获取指定订单详情
     */
    ShopOrderDetail detailByApp(Long id);

    /**
     * 通过订单状态与商户id获取带分页的订单列表
     */
    List<ShopOrderDetail> getListByUserAndStatus(Long memberId,Integer status,String pageSize,String currentPage);

    List<ShopOrderDetail> getListBySearchValue(Long memberId,String searchValue,String pageSize, String currentPage);

    /**
     * 通过订单编号查询对应的订单
     * @param orderId
     * @return
     */
    List<ShopOrder> getObjByOrderId(String orderId);

    /**
     * 关联对应发货表查询对应的发货信息
     * @param warehouseDeliveryReportModel
     * @return
     */
    List<ShopOrderDeliveryModel>  getOrderAndDelivery(WarehouseDeliveryReportModel warehouseDeliveryReportModel);

    /**
     * 购买后保存订单
     * @param placeOrderModel
     * @param shopMemberModel
     * @return
     */
    ShopOrder saveOrder(PlaceOrderModel placeOrderModel, ShopMemberModel shopMemberModel);

    ShopOrder getOneByChannelOrderNo(String channelOrderNo);

    boolean cancelOrder(Long id);

    boolean updateOrderStatus(Long id,Integer status);

    List<GetOrderStatusNumByMemberModel> getOrderStatusNumByMember(Long memberId);

    List<ShopOrder> getTimeoutOrder(Date time);

    List<ShopOrder> getByReceived();

    List<ShopOrder> getRefundPeriod();

    Integer countOrderDayTotal();

    ShopOrder getByOrderSn(String orderSn);

    ShopOrder getByOrderSnWaitingSettle(String orderSn);

    ShopOrder getShopOrderByOutOrderId(String outOrderId);

    void updateShopOrderToNull(Long id);
    /**
     * 获取未上传支付凭证的银行汇款的订单
     * @return
     */
    List<ShopOrder> getBankPayOrder();

    List<ShopOrderModel> getModelList(ShopOrderModel queryForm);

    List<ShopOrder> getListByPayType();

    List<OrderStaticModel> getOrderStaticModel(List<String> dates);

    /**
     * 查询所有正在支付报关中的订单
     * @return
     */
    List<ShopOrder> getByApplyToCustomsState();

    /**
     * 查询所有保税仓联动指挥未报关和报关失败的订单
     * @return
     */
    List<ShopOrder> getByApplyToCustomsStateAndStatus();

    List<ShopOrderProductExModel> getShopOrderProductExModel(ShopOrderModel queryForm);

    List<ShopOrderExModel> getShopOrderExModel(ShopOrderModel queryForm);

    List<ShopOrder> getByReceivedOfOverseas();

    ShopOrder getBySubOrderId(String subOrderId);

    TableDataInfo getModelListByPos(ShopOrderModel queryForm,Integer pageSize, Integer currentPage);

    @Transactional(rollbackFor = Exception.class)
    void saveOrderByPos(ShopOrder order, List<ShopCartItem> shopCartItemList);

    List<ShopOrder> getListByPosId(Long posId,Integer isDailySettlement,Integer saleSettleType);

    List<ShopOrder> getListBySettleDate(String settleDate,Long salesPointId,Integer saleSettleType) throws Exception;

    String exportSalesOrderReport(ShopSalesReportModel reportModel, TemplateExportParams templateExportParams);

    String exportPointSaleDailyReport(ShopSalesReportModel reportModel, TemplateExportParams templateExportParams);

    String exportPointSaleDailyReportOnLine(ShopSalesReportModel reportModel, TemplateExportParams templateExportParams);

    String exportCommoditySaleDetailsReport(ShopSalesReportModel reportModel);

    Integer getCountByDistributorId(Long id,Date beginTime,Date endTime);

    List<ShopOrder> getOrderByMemberId(Long memberId,Integer status,Integer warehouseType);

    void setDistributorAndPromoter(ShopOrder order, Long memberId, String belongPromoterId);

    void setAlliance(ShopOrder order, Long memberId, String belongPromoterId);
    /**
     * 更新是否已推单状态
     * @param id
     * @param isPushWarehouse
     * @return
     */
    boolean udpateIsPushWarehouse(Long id, Integer isPushWarehouse);

    Integer getTotalCountBySearchValue(Long memberId, String searchValue);

    Integer getTotalCountByUserAndStatus(Long memberId, Integer status);

    List<ShopOrder> findBondedWarehouseOrderToPush();

    List<ShopOrderProductExModel> getOfflineList(Integer type);

    List<ShopOrderProductExModel> getCashOrderList(Integer type);

    List<ShopPayTypeReportModel> getOfflinePayTypeList(Integer type);

    List<ShopPayTypeReportModel> getCashOrderPayTypeList(Integer type);

    @Transactional
    Boolean updateShopOrderDeliveryById(List<ShopOrderDeliveryInfoModel> array,Long orderId);

    Map<String, Object> getOrderAmountTotal(String beginTime, String endTime, List<Integer> statusList);
}
