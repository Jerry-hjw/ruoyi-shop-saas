package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModifyMemberRequestBody extends RequestBody {

    /** 用户名 */
    @ApiModelProperty(value = "用户名",example = "__REDACTED_NAME__")
    private String username;

    /** 性别：0->未知；1->男；2->女 */
    @ApiModelProperty(value = "性别",example = "0")
    private String gender;

    /** 生日 */
    @ApiModelProperty(value = "生日",example = "2020-02-28")
    private String birthday;

    /** 手机号码 */
    @ApiModelProperty(value = "手机号码",example = "123456")
    private String phone;

    /** 验证码 */
    @ApiModelProperty(value = "验证码",example = "123456")
    private String smsCode;

    @ApiModelProperty(value = "图片")
    private String icon;

    /** 区号 */
    @ApiModelProperty(value = "区号",example = "86")
    private String areaCode;

    private String realName;

    private Integer cardType;

    private String cardNumber;

}
