package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetWarehouseRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetOrderCashListByPosRequestBody extends RequestBody {

    @ApiModelProperty(value = "当前页")
    private Integer currentPage;

    @ApiModelProperty(value = "每页条数")
    private Integer pageSize;

    @ApiModelProperty(value = "销售日期")
    private String saleDate;

    @ApiModelProperty(value = "单号")
    private String orderSn;

    @ApiModelProperty(value = "支付方式")
    private Integer payType;

    @ApiModelProperty(value = "订单状态：0：待支付；1：已支付")
    private Integer orderStatus;

    @ApiModelProperty(value = "关键字（订单状态为已支付时查询订单号或者手机号码）")
    private String keyword;

}
