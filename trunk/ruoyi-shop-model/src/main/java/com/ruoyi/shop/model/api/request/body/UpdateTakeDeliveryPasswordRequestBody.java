package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UpdateTakeDeliveryPasswordRequestBody extends RequestBody {

    /** 手机号 */
    @ApiModelProperty(value = "手机号",example = "10086")
    private String phone;

    /** 旧密码 */
    @ApiModelProperty(value = "旧密码",example = "Aa123456")
    private String oldPassword;

    /** 密码 */
    @ApiModelProperty(value = "密码",example = "Aa123456")
    private String password;

    /** 验证码 */
    @ApiModelProperty(value = "验证码",example = "4396")
    private String smsCode;

    /** 区号 */
    @ApiModelProperty(value = "区号",example = "86")
    private String areaCode;

    /**
     * 查看提货密码时是否需要输入提货密码：0.否 1.是
     */
    @ApiModelProperty(value = "查看提货密码时是否需要输入提货密码",example = "0.否 1.是")
    private Integer isTakePasswordByQrcode;

    /**
     * 申请提货时是否需要输入提货密码：0.否 1.是
     */
    @ApiModelProperty(value = "申请提货时是否需要输入提货密码",example = "0.否 1.是")
    private Integer isTakePasswordByDelivery;

}
