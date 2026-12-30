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
 * 分销商对象 shop_distributor_apply
 *
 * @author ruoyi
 * @date 2021-04-06
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_distributor_apply")
@KeySequence(value = "seq_shop_distributor_apply")
public class ShopDistributorApply implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    @Excel(name = "申请编号", sort = 1)
    private Long id;

    /**
     * 分销商名称
     */
    @Excel(name = "分销商名称", sort = 2)
    private String name;

    /**
     * 联系电话
     */
    @Excel(name = "联系电话", sort = 3)
    private String contactsPhone;

    /**
     * 联系人
     */
    @Excel(name = "联系人", sort = 4)
    private String contactsPerson;

    /**
     * 分销商状态： 0 - 待审批，1- 审批通过, 2 - 审批不通过
     */
    @Excel(name = "分销商状态", sort = 5, readConverterExp = "： 0 - 待审批，1- 审批通过, 2 - 审批不通过")
    private Integer auditStatus;

    /**
     * 注册（申请）时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 6)
    private Date createTime;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 7)
    private Date updateTime;

    @TableField(exist = false)
    @Excel(name = "审批人ID", sort = 8)
    private String approvedBy;

    /**
     * 分销商类型（0企业/组织 1个人）
     */
    @Excel(name = "分销商类型", readConverterExp = "0企业/组织 1个人", sort = 9)
    private Integer distributorType;


    @Excel(name = "邮箱", sort = 10)
    private String email;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "审核时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 11)
    private Date auditTime;
}
