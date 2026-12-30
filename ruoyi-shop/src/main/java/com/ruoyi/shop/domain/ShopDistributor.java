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
 * 分销商对象 shop_distributor
 *
 * @author ruoyi
 * @date 2021-04-06
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_distributor")
@KeySequence(value = "seq_shop_distributor")
public class ShopDistributor implements Serializable {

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
     * 分销商名称
     */
    @Excel(name = "联系电话", sort = 3)
    private String contactsPhone;

    @Excel(name = "分销商类型", sort = 4, readConverterExp = "0=企业/组织,1=个人")
    private Integer distributorType;

    /**
     * 分销商编码，会员或经销商申请时的推荐码
     */
    @Excel(name = "分销商编码", sort = 5)
    private String distributorCode;

    /**
     * 佣金分成比例
     */
    @Excel(name = "分成比例", sort = 6)
    private BigDecimal shareRatio;


    @TableField(exist = false)
    @Excel(name = "审批人", sort = 7)
    private String approvedName;

    @TableField(exist = false)
    @Excel(name = "会员等级", sort = 8)
    private String memberLevelName;

    /**
     * 分销商状态： 0 - 待审批，1- 审批通过, 2 - 审批不通过
     */
    @Excel(name = "审批状态", readConverterExp = "0=待审批,1=审批通过,2=审批不通过", sort = 9)
    private Integer auditStatus;

    /**
     * 注册（申请）时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 10)
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "审核时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 11)
    private Date auditTime;

    @Excel(name = "状态", readConverterExp = "0=关闭,1=开启", sort = 12)
    private String status;

    /**
     * 经销商类型：1 - 一级分销商, 2 - 二级分销商
     */
//    @Excel(name = "经销商类型")
    private Integer type;

    /**
     * 创建人员
     */
    private String createBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 更新人员
     */
    private String updateBy;

    /**
     * 审批人ID
     */
//    @Excel(name = "审批人ID")
    private Long approvedBy;

    private Long memberLevelId;

    private Integer companyType;

    private String certificatesNo;

    private String certificatesPic;

    private String contactsPerson;

    private String email;

    private String identityPicPositive;

    private String identityPicNegative;

    private Integer certificatesType;

    /**
     * 会员id
     */
    private Long memberId;

    @TableField(exist = false)
    private String memberPhone;


    @TableField(exist = false)
    private String applyBeginTime;

    @TableField(exist = false)
    private String applyEndTime;

    @TableField(exist = false)
    private String auditBeginTime;

    @TableField(exist = false)
    private String auditEndTime;

    @TableField(exist = false)
    private ShopDistributor secDistributor;

    @TableField(exist = false)
    private String secDistributorName;

}
