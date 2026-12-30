package com.ruoyi.shop.model.api.request.body.umf;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetUmfPaymentRequestBody extends RequestBody {
    @ApiModelProperty(value = "订单id")
    private Long id;
    @ApiModelProperty(value = "kycId")
    private Long kycId;
    @ApiModelProperty(value = "支付方式")
    private Integer payType;

}
