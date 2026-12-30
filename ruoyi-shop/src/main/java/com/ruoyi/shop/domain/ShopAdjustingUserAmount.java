package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 账户调整申请对象 shop_adjusting_user_amount
 *
 * @author ruoyi
 * @date 2022-04-17
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_adjusting_user_amount")
@KeySequence(value = "seq_shop_adjusting_user_amount")
public class ShopAdjustingUserAmount implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 分销商 */
    @Excel(name = "用户ID")
    private Long accountId;

    /** 账户金额类型（0=&gt;冻结金额，1=&gt;可用金额） */
    @Excel(name = "操作类型" , readConverterExp = "0=减少,1=增加 2=冻结,3=解冻")
    private Integer subAccountType;

    /** 调整金额 */
    @Excel(name = "调整金额")
    private BigDecimal amount;

    /** 状态：0待审批；1已拒绝；2已完成 */
    @Excel(name = "状态", readConverterExp = "0=待审批；1=已拒绝 2=已完成")
    private Integer status;

    /** 拒绝理由（由审核人填写） */
    @Excel(name = "拒绝理由" , readConverterExp = "由=审核人填写")
    private String rejectReason;

    /** 附言（由操作人填写） */
    @Excel(name = "备注")
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 操作人（sys_user） */
    @Excel(name = "操作人" , readConverterExp = "s=ys_user")
    private Long creator;

    /** 审核时间 */
    @Excel(name = "审核时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 审核人（sys_user） */
    @Excel(name = "审核人" , readConverterExp = "s=ys_user")
    private Long approver;

    @TableField(exist = false)
    private String accountName;

    @TableField(exist = false)
    private String creatorName;

    @TableField(exist = false)
    private String approverName;

    private String selectId;
}
