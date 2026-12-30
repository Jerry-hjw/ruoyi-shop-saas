package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RegisterRequestBody extends RequestBody {

    /**
     * 用戶名
     */
    @ApiModelProperty(value = "用戶名", example = "Issac")
    private String username;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号", example = "10086")
    private String phone;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "区号", example = "10086")
    private String areaCode;

    /**
     * 验证码
     */
    @ApiModelProperty(value = "验证码", example = "4396")
    private String smsCode;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码", example = "Aa123456")
    private String password;

    /**
     * 邀请码
     */
    @ApiModelProperty(value = "邀请码", example = "Aa123456")
    private String invitationCode;

    private String uuid;

    private String imageCode;

    @ApiModelProperty(value = "提货密码", example = "Aa123456")
    private String takeDeliveryPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getSmsCode() {
        return smsCode;
    }

    public void setSmsCode(String smsCode) {
        this.smsCode = smsCode;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getInvitationCode() {
        return invitationCode;
    }

    public void setInvitationCode(String invitationCode) {
        this.invitationCode = invitationCode;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getImageCode() {
        return imageCode;
    }

    public void setImageCode(String imageCode) {
        this.imageCode = imageCode;
    }
}
