package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignRegisterRequestBody extends RequestBody {

    @Signature
    @ApiModelProperty(value = "username")
    private String username;

    @Signature
    @ApiModelProperty(value = "phone")
    private String phone;

    @Signature
    @ApiModelProperty(value = "password")
    private String password;

    @Signature
    @ApiModelProperty(value = "invitationCode")
    private String invitationCode;

    @Signature
    @ApiModelProperty(value = "areaCode")
    private String areaCode;

    @Signature
    @ApiModelProperty(value = "takeDeliveryPassword")
    private String takeDeliveryPassword;

}
