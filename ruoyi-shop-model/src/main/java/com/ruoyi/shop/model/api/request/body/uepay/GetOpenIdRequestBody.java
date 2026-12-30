package com.ruoyi.shop.model.api.request.body.uepay;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class GetOpenIdRequestBody extends RequestBody {
    @ApiModelProperty(value = "Code")
    private String code;
}
