package com.ruoyi.shop.model.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetOrderStatusNumByMemberModel {

    @ApiModelProperty(value = "订单状态")
    private Integer status;

    @ApiModelProperty(value = "订单数量")
    private Integer num;

}
