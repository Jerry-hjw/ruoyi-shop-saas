package com.ruoyi.shop.model.api.request.body.takeDelivery;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CheckPasswordRequestBody extends RequestBody {
    @ApiModelProperty(value = "提货密码")
    private String password;

}
