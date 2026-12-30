package com.ruoyi.model.api.v1.request.body.foreign;

import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignSyncDeviceTokenRequestBody extends RequestBody {

    /** 手机号码 */
    @Signature
    @ApiModelProperty(value = "手机号码",example = "123456")
    private String phone;

    /** 区号 */
    @Signature
    @ApiModelProperty(value = "区号",example = "86")
    private String areaCode;

    @Signature
    @ApiModelProperty(value = "设备token",example = "Aa123456")
    private String deviceToken;

    @Signature
    @ApiModelProperty(value = "是否为Google FCM 推送",example = "0-否， 1-是", required = true)
    private Integer isGooglePlay;

}
