package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 银行账户对象 shop_bank_account
 *
 * @author ruoyi
 * @date 2021-05-15
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_bank_account")
@KeySequence(value = "seq_shop_bank_account")
public class ShopBankAccount implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 分销商ID */
    @Excel(name = "分销商ID")
    private Long distributorId;

    /** 真实姓名 */
    @Excel(name = "真实姓名")
    private String accountName;

    /** 身份证号码 */
    @Excel(name = "身份证号码")
    private String identityCard;

    /** 开户银行 */
    @Excel(name = "开户银行")
    private String bankName;

    /** 银行卡卡号 */
    @Excel(name = "银行卡卡号")
    private String accountNo;

    /** 预留手机号码 */
    @Excel(name = "预留手机号码")
    private String phone;

    /** 创建时间 */
    private Date createTime;

    /** 设为默认（0不是默认 1是默认） */
    @Excel(name = "设为默认" , readConverterExp = "0=不是默认,1=是默认")
    private Integer isDefault;

    /** 会员id */
    private Long memberId;

    /** 加盟商id */
    private Long franchiseeId;
}
