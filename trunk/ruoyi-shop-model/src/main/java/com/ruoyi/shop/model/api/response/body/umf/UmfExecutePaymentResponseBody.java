package com.ruoyi.shop.model.api.response.body.umf;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author ruoyi
 */

@Data
public class UmfExecutePaymentResponseBody extends ResponseBody {

    @ApiModelProperty(value = "订单流水号")
    private String orderSn;

    @ApiModelProperty(value = "出单号")
    private String outOrderId;


}
