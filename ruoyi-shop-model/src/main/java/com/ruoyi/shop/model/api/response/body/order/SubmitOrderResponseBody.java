package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * AddCartItemResponseBody
 *
 * @author ruoyi
 */
@Data
public class SubmitOrderResponseBody extends ResponseBody {

    @ApiModelProperty(value = "订单ID",example = "1")
    private Long orderId;

    @ApiModelProperty(value = "支付金额",example = "300.00")
    private BigDecimal payPrice;

    @ApiModelProperty(value = "银行汇款限额")
    private boolean bankLimit;

    @ApiModelProperty(value = "剩余支付时间")
    private Long time;

    @ApiModelProperty(value = "汇率",example = "1.0315")
    private BigDecimal exchangeRate;

    @ApiModelProperty(value = "葡币金额",example = "300.00")
    private BigDecimal mopPrice;

}
