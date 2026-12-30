package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.*;
import com.ruoyi.shop.model.ex.ShopCommoditySalesDetailExModel;
import com.ruoyi.shop.model.ex.ShopOrderExModel;
import com.ruoyi.shop.model.ex.ShopOrderProductExModel;
import com.ruoyi.shop.model.order.GetOrderStatusNumByMemberModel;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 *
 * @author ruoyi
 * @date 2021-02-22
 */
public interface ShopOrderMapper extends BaseMapper<ShopOrder> {

    /**
     * 批量发货
     */
    int delivery(@Param("list") List<ShopOrderDeliveryParam> deliveryParamList);

    int updateByExampleSelective(@Param("record") ShopOrder record, @Param("example") ShopOrderExample example);

    /**
     * 获取订单详情
     */
    ShopOrderDetail getDetail(@Param("id") Long id);

    /**
     * H5获取订单详情
     * @param id
     * @return
     */
    ShopOrderDetail getDetailByApp(@Param("id") Long id);

    List<ShopOrderDetail> getListByUserAndStatus(@Param("memberId") Long memberId,@Param("status") Integer status,@Param("pageSize") Integer pageSize,@Param("currentPage") Integer currentPage);

    List<ShopOrderDetail> getListByUserAndStatusOverseas(@Param("memberId") Long memberId,@Param("status") Integer status,@Param("pageSize") Integer pageSize,@Param("currentPage") Integer currentPage);

    List<ShopOrderDetail> getListBySearchValue(@Param("orderIds") List<Long> orderIds,@Param("pageSize") Integer pageSize,@Param("currentPage") Integer currentPage);

    List<ShopOrder> getObjByOrderId(@Param("orderId") String orderId);

    List<ShopOrderDeliveryModel> getOrderAndDelivery(@Param("w") WarehouseDeliveryReportModel warehouseDeliveryReportModel);

    int updateOrderStatus(@Param("id") Long id,@Param("status") Integer status);

    List<GetOrderStatusNumByMemberModel> getOrderStatusNumByMember(@Param("memberId") Long memberId);

    Integer getOrderStatusNumByMemberOverseas(@Param("memberId") Long memberId,@Param("status") Integer status);

    List<ShopOrder> getTimeoutOrder(@Param("time") Date time);

    void updateOrderToNull(@Param("id") Long id);

    List<ShopOrderModel> selectOrderModelList(ShopOrderModel queryForm);

    List<OrderStaticModel> selectOrderStaticModel(@Param("dates") List<String> dates);

    List<ShopOrderProductExModel> getShopOrderProductExModel(ShopOrderModel queryForm);

    List<ShopOrderExModel> getShopOrderExModel(ShopOrderModel queryForm);

    void resetRefundType(ShopOrder order);

    Integer getTotalCountBySearchValue(@Param("orderIds") List<Long> orderIds);

    Integer getTotalCountByUserAndStatusOverseas(@Param("memberId") Long memberId,@Param("status") Integer status);

    Integer getTotalCountByUserAndStatus(@Param("memberId") Long memberId,@Param("status") Integer status);
    List<ShopPayTypeReportModel> getPayTypeReportList(@Param("model") ShopSalesReportModel reportModel, @Param("type")String type);

    List<ShopOrderProductExModel> getPointSaleOrderProductList(@Param("model") ShopSalesReportModel reportModel);

    List<ShopPayTypeReportModel> getPointSalePayTypeReportList(@Param("model") ShopSalesReportModel reportModel);

    List<ShopCommoditySalesDetailExModel> getProductSalesOrderDetailList(@Param("model") ShopSalesReportModel reportModel);

    int updateIsPushWarehouse(@Param("id") Long id,@Param("isPushWarehouse") Integer isPushWarehouse);

    List<ShopOrderProductExModel> getOfflineOrCashOrderList(@Param("model") ShopSalesReportModel reportModel);

    List<ShopPayTypeReportModel> getOfflineOrCashOrderPayTypeList(@Param("model") ShopSalesReportModel reportModel);

    ShopOrderDetail getDetailByIdAndWarehouseSubId(@Param("id") Long id,@Param("warehouseSubId") Long warehouseSubId);

    Map<String, Object> getOrderAmountTotal(@Param("beginTime") String beginTime, @Param("endTime")String endTime, @Param("statusList")List<Integer> statusList);

    ShopOrder SelectOrderByLock(@Param("id") Long id);
}
