package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 实名注册对象 shop_kyc_info
 *
 * @author ruoyi
 * @date 2021-03-16
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_kyc_info")
@KeySequence(value = "seq_shop_kyc_info")
public class ShopKycInfo implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 真实姓名 */
    @Excel(name = "真实姓名")
    private String realName;

    /** 身份证号 */
    @Excel(name = "身份证号")
    private String cardNumber;

    /** 添加时间 */
    @Excel(name = "添加时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 是否默认 0不是，1是 */
    @Excel(name = "是否默认 0不是，1是")
    private Integer defaultSelected;

    /** 会员id */
    @Excel(name = "会员id")
    private Long memberId;

    private String identityPicPositive;

    private String identityPicNegative;

    private Integer bankType;

    private String bankName;

    private String bankAccount;

    private Integer cardType;

    private String bankCode;

    private String binInfoId;

    private Long bankInfoId;

    private String bankCardType;
}
