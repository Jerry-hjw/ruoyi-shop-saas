package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商城提现对象 shop_withdraw_record
 *
 * @author ruoyi
 * @date 2021-04-19
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_withdraw_record")
@KeySequence(value = "seq_shop_withdraw_record")
public class ShopWithdrawRecord implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 提现状态（0待审核 1待转账 2已转账 3已拒绝） */
    @Excel(name = "提现状态" , readConverterExp = "0=待审核,1=待转账,2=已转账,3=已拒绝",sort = 8)
    private Integer status;

    /** 提现金额 */
    @Excel(name = "提现金额",sort = 6)
    private BigDecimal withdrawAmount;

    /** 提现时间 */
    @Excel(name = "提现时间" , width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss",sort = 7)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date withdrawTime;

    /** 提现手续费 */
    private BigDecimal withdrawCharge;

    /** 身份证 */
    private String owerCard;

    /** 银行卡 */
    @Excel(name = "银行卡",sort = 4)
    private String bankCard;

    /** 流水编号 */
    @Excel(name = "流水编号",sort = 5)
    private String serialNo;

    /** 到账金额 */
    @Excel(name = "到账金额",sort = 9)
    private BigDecimal arrivalAmount;

    /** 分销商ID */
    private Long distributorId;

    @TableField(exist = false)
    private String distributorName;

    private String note;

    /** 开始时间 */
    @JsonIgnore
    @TableField(exist = false)
    private String beginTime;

    /** 结束时间 */
    @JsonIgnore
    @TableField(exist = false)
    private String endTime;

    /** 银行名称 */
    private String bankName;

    /** 用户id */
    private Long memberId;

    /** 加盟商id */
    private Long franchiseeId;

    @TableField(exist = false)
    @Excel(name = "账号名称", sort = 3)
    private String accountName;

    @TableField(exist = false)
    @Excel(name = "会员名称", sort = 1)
    private String userName;

    @TableField(exist = false)
    @Excel(name = "会员手机号", sort = 2)
    private String phone;

    /** 凭证图片 */
    private String voucherPic;
}
