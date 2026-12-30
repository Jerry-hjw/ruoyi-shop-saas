package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignGetOrderDetailRequestBody extends RequestBody {

    @Signature
    @ApiModelProperty(value = "ID",example = "1")
    private Long id;
}
