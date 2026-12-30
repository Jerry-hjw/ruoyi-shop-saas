package com.ruoyi.shop.model.api.response.body.uepay;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class GetOpenIdResponseBody extends ResponseBody {
    @ApiModelProperty(value = "accessToken")
    private String accessToken;

    @ApiModelProperty(value = "expiresIn")
    private Integer expiresIn;

    @ApiModelProperty(value = "refreshToken")
    private String refreshToken;

    @ApiModelProperty(value = "openid")
    private String openid;

    @ApiModelProperty(value = "scope")
    private String scope;

    @ApiModelProperty(value = "isSnapshotuser")
    private Integer isSnapshotuser;

    @ApiModelProperty(value = "unionid")
    private String unionid;
}
