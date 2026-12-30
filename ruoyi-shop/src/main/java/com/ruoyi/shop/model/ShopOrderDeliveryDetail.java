package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderDelivery;
import com.ruoyi.shop.domain.ShopOrderDeliveryItem;
import com.ruoyi.shop.domain.ShopOrderOperateHistory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class ShopOrderDeliveryDetail extends ShopOrderDelivery {

    @Getter
    @Setter
    @ApiModelProperty("订单商品列表")
    private List<ShopOrderDeliveryItem> orderDeliveryItemList;

    @Getter
    @Setter
    @ApiModelProperty("订单")
    private ShopOrder shopOrder;

    @Getter
    @Setter
    @ApiModelProperty("订单操作记录列表")
    private List<ShopOrderOperateHistory> historyList;

    @Getter
    @Setter
    private String distributorName;
}
