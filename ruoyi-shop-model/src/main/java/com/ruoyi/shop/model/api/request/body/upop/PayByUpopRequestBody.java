package com.ruoyi.shop.model.api.request.body.upop;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PayByUpopRequestBody extends RequestBody {
    @ApiModelProperty(value = "订单id")
    private Long id;
    @ApiModelProperty(value = "kycId")
    private Long kycId;

}
