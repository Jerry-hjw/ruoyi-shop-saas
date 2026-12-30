package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SmcBankListModel {
    /**
     * ID
     */
    @ApiModelProperty(value = "ID", example = "1")
    private Long id;

    /**
     * 分销商ID
     */
    @ApiModelProperty(value = "分销商ID", example = "00001")
    private Long distributorId;

    /**
     * 真实姓名
     */
    @ApiModelProperty(value = "真实姓名", example = "__REDACTED_NAME__")
    private String accountName;

    /**
     * 身份证号码
     */
    @ApiModelProperty(value = "身份证号",example = "441212121212", required = true)
    private String identityCard;

    /**
     * 开户银行
     */
    @ApiModelProperty(value = "开会银行名称",example = "中国银行", required = true)
    private String bankName;

    /**
     * 银行卡卡号
     */
    @ApiModelProperty(value = "银行卡卡号",example = "626666666", required = true)
    private String accountNo;

    /**
     * 预留手机号码
     */
    @ApiModelProperty(value = "预留手机号",example = "10086", required = true)
    private String phone;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", example = "2020-01-01 10:00:00")
    private String createTime;

    /**
     * 设为默认（0不是默认 1是默认）
     */
    @ApiModelProperty(value = "设为默认（0不是默认 1是默认）", example = "0")
    private Integer isDefault;

    /**
     * 会员id
     */
    @ApiModelProperty(value = "会员id", example = "00001")
    private Long memberId;

    /**
     * 加盟商id
     */
    @ApiModelProperty(value = "加盟商id", example = "00001")
    private Long franchiseeId;
}
