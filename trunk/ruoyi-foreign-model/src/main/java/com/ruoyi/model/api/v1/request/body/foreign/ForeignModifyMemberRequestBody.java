package com.ruoyi.model.api.v1.request.body.foreign;

import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignModifyMemberRequestBody extends RequestBody {

    /** 手机号码 */
    @Signature
    @ApiModelProperty(value = "手机号码",example = "123456")
    private String phone;

    /** 区号 */
    @Signature
    @ApiModelProperty(value = "区号",example = "86")
    private String areaCode;

    /** 用户名 */
    @Signature
    @ApiModelProperty(value = "用户名",example = "__REDACTED_NAME__")
    private String username;

    /** 性别：0->未知；1->男；2->女 */
    @Signature
    @ApiModelProperty(value = "性别",example = "0")
    private Integer gender;

    /** 生日 */
    @Signature
    @ApiModelProperty(value = "生日",example = "2020-02-28")
    private String birthday;

    /** 新密码 */
    @Signature
    @ApiModelProperty(value = "新密码",example = "123456")
    private String password;

    /** 提货密码 */
    @Signature
    @ApiModelProperty(value = "提货密码",example = "123456")
    private String takePassword;

    /**
     * 查看提货密码时是否需要输入提货密码：0.否 1.是
     */
    @Signature
    @ApiModelProperty(value = "查看提货密码时是否需要输入提货密码",example = "0.否 1.是")
    private Integer isTakePasswordByQrcode;

    /**
     * 申请提货时是否需要输入提货密码：0.否 1.是
     */
    @Signature
    @ApiModelProperty(value = "申请提货时是否需要输入提货密码",example = "0.否 1.是")
    private Integer isTakePasswordByDelivery;
}
