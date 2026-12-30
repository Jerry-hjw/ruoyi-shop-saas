package com.ruoyi.shop.model.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.shop.domain.ShopOrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ShopOrderItemModel extends ShopOrderItem {

    private Long shopPortionReturnProductId;

    private Long refundCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createBeginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createEndTime;

    private BigDecimal Amount;
}
