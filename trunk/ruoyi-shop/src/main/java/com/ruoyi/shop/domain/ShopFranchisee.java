package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.*;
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
 * 【加盟商】对象 shop_franchisee
 *
 * @author ruoyi
 * @date 2021-12-24
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_franchisee")
@KeySequence(value = "seq_shop_franchisee")
public class ShopFranchisee implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 加盟商姓名 */
    @Excel(name = "加盟商姓名")
    private String name;

    @Excel(name = "会员注册号码")
    @TableField(exist = false)
    private String memberPhone;

    /** 加盟商类型（0==初级加盟商；1==高级加盟商；2==区域加盟商；3==省级加盟商） */
    @Excel(name = "加盟商类型" , readConverterExp = "0=初级加盟商,1=高级加盟商,2=区域加盟商,3=省级加盟商")
    private Integer type;

    /** 省份id */
    @Excel(name = "省份")
    @TableField(exist = false)
    private String province;

    /** 市区id */
    @Excel(name = "城市")
    @TableField(exist = false)
    private String urbanDistrict;

    /** 省份id */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long provinceId;

    /** 市区id */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long urbanDistrictId;

    /** 审核状态（0==未审核；1==审核通过；2==审核拒绝） */
    @Excel(name = "审核状态" , readConverterExp = "0=未审核,1=审核通过,2=审核拒绝")
    private Integer auditStatus;

    /** 是否直属加盟（0==否；1==是） */
    @Excel(name = "是否直属加盟" , readConverterExp = "0=否,1=是")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isDirectlyUnder;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String phone;

    /** 邮箱 */
    @Excel(name = "邮箱")
    private String email;

    /** 加盟商状态（0==停用；1==启用） */
    @Excel(name = "加盟商状态" , readConverterExp = "0=停用,1=启用")
    private Integer status;

    /** 证件类型 */
    private Integer certificatesType;

    /** 证件号码 */
    private String certificatesNo;

    /** 身份证正面 */
    private String identityPicPositive;

    /** 身份证反面 */
    private String identityPicNegative;

    /** 创建人id */
    private Long creator;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 审核人id */
    @Excel(name = "审核人")
    @TableField(exist = false)
    private String approveName;

    /** 审核人id */
    private Long approve;

    /** 审核时间 */
    @Excel(name = "审核时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approvedTime;

    /** 会员id */
    private Long memberId;

    @TableField(exist = false)
    private String bankName;

    @TableField(exist = false)
    private String cardNumber;

    @TableField(exist = false)
    private String cardName;

    @TableField(exist = false)
    private Date applyBeginTime;

    @TableField(exist = false)
    private Date applyEndTime;

    @TableField(exist = false)
    private String cityName;

    /** 删除状态（0->未删除； 1->已删除） */
    private Integer deleteStatus;

    private Long parentId;

}
