package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
@Data
public class MemberProfileResponseBody extends ResponseBody {

    @ApiModelProperty(value = "会员ID", example = "1")
    private Long memberId;

    @ApiModelProperty(value = "用户名", example = "Lucky")
    private String username;

    @ApiModelProperty(value = "性別", example = "0")
    private Integer gender;

    @ApiModelProperty(value = "手机号", example = "__REDACTED_PHONE__")
    private String phone;

    @ApiModelProperty(value = "可用积分", example = "5000")
    private Long integration;

    @ApiModelProperty(value = "商品收藏数", example = "20")
    private Integer collectionNumber;

    @ApiModelProperty(value = "领取优惠券数", example = "30")
    private Integer couponNumber;

    @ApiModelProperty(value = "生日", example = "19990909")
    private Date birthday;

    @ApiModelProperty(value = "头像", example = "/profile/2021/04/30/2f49041e-704e-45aa-a122-c808c7aa1af2.png")
    private String headIcon;

    @ApiModelProperty(value = "分销商ID", example = "1")
    private Long distributorId;

    @ApiModelProperty(value = "加盟商ID", example = "1")
    private Long franchiseeId;

    @ApiModelProperty(value = "昵称", example = "Lucky")
    private String nickname;

    private Integer auditStatus;

    private String status;

    private String realName;

    private String cardNumber;

    private Integer cardType;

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

    @ApiModelProperty(value = "加盟商审核状态")
    private Integer franchiseeAuditStatus;

    @ApiModelProperty(value = "加盟商状态")
    private Integer franchiseeStatus;


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getHeadIcon() {
        return headIcon;
    }

    public void setHeadIcon(String headIcon) {
        this.headIcon = headIcon;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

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

    public Long getIntegration() {
        return integration;
    }

    public void setIntegration(Long integration) {
        this.integration = integration;
    }

    public Integer getCollectionNumber() {
        return collectionNumber;
    }

    public void setCollectionNumber(Integer collectionNumber) {
        this.collectionNumber = collectionNumber;
    }

    public Integer getCouponNumber() {
        return couponNumber;
    }

    public void setCouponNumber(Integer couponNumber) {
        this.couponNumber = couponNumber;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Long getDistributorId() {
        return distributorId;
    }

    public void setDistributorId(Long distributorId) {
        this.distributorId = distributorId;
    }
    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public Integer getCardType() {
        return cardType;
    }

    public void setCardType(Integer cardType) {
        this.cardType = cardType;
    }
}
