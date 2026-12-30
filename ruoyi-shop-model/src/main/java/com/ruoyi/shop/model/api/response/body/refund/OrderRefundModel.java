package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.shop.model.api.response.body.order.GetOrderListProductModel;
import com.ruoyi.shop.model.api.response.body.order.GetOrderRefundListProductModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author haojun.wu
 */
@ApiModel
@Data
public class OrderRefundModel {

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "退款状态", example = "退款状态：0->审核中；1->审核通过；2->商品寄回；3->审核拒绝；4->退款失败；5->退款成功")
    private Integer status;

    @ApiModelProperty(value = "申请退款日期", example = "2021-05-19 10:22:44")
    private String refundDate;

    @ApiModelProperty(value = "退货单id")
    private Long id;

    @ApiModelProperty(value = "退货金额")
    private BigDecimal returnAmount;

    List<GetOrderRefundListProductModel> orderProductList;

    @ApiModelProperty(value = "仓库类型(0:保税仓; 1:国内仓； 2:海外仓)")
    private Integer warehouseType;

}
