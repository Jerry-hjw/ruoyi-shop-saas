package com.ruoyi.shop.model.api.response.body.refund;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@ApiModel
@Data
public class GetRefundListModel {
    @ApiModelProperty(value = "订单ID", example = "1")
    private Long orderId;

    @ApiModelProperty(value = "退款状态", example = "1")
    private Integer status;

    @ApiModelProperty(value = "申请时间", example = "2021-05-20 11:54:12")
    private String createTime;

    @ApiModelProperty(value = "退款金额", example = "1314.00")
    private BigDecimal amount;

    @ApiModelProperty(value = "退款商品信息")
    private List<RefundProductModel> refundProductModels;
}
