package com.ruoyi.model.api.v1.request.body.foreign;

import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignUpdateB2bStatusRequestBody extends RequestBody {

    @Signature
    @ApiModelProperty(value = "id")
    private Long id;

    @Signature
    @ApiModelProperty(value = "订单状态(3:确认，5:取消)")
    private Integer status;
}
