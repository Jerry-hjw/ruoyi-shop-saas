package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignGetB2bStockOutStatusRequestBody extends RequestBody {

    @Signature
    @ApiModelProperty(value = "id")
    private Long id;
}
