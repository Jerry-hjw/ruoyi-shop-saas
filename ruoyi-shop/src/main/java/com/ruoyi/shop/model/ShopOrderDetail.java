package com.ruoyi.shop.model;

import com.ruoyi.model.domain.ErpStockOut;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.order.ShopOrderItemModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 订单详情信息
 * Created by macro on 2018/10/11.
 */
@Data
public class ShopOrderDetail extends ShopOrder {

    @ApiModelProperty("订单商品列表")
    private List<ShopOrderItem> orderItemList;

    @ApiModelProperty("订单操作记录列表")
    private List<ShopOrderOperateHistory> historyList;

    private String secDistributorName;

    private String warehouseSubName;

    private String promoterName;

    private String salesPointName;

    @ApiModelProperty("订单商品列表")
    private List<ShopOrderItemModel> orderItemModelList;

    @ApiModelProperty("出仓单列表")
    private List<ErpStockOut> erpStockOutList;

    private Integer refundStatus;

    private Long shopTakeDeliveryMaxId;

    private List<ShopOrderReturnApply> orderReturnApplyList;

    private List<ErpTakeDeliveryRecord> takeDeliveryRecordList;

    private List<ShopOrderDelivery> deliveryList;

    private List<RealTimeDataLog> realTimeDateLogList;

}
