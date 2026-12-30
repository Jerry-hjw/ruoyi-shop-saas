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
public class SendUmfSmsCodeResponseBody extends ResponseBody {

    @ApiModelProperty(value = "订单ID")
    private Long id;

    @ApiModelProperty(value = "订单流水号")
    private String orderSn;

    @ApiModelProperty(value = "订单支付金额")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "订单创建时间")
    private Date createTime;

    @ApiModelProperty(value = "银行列表")
    String bankListJson;


}
