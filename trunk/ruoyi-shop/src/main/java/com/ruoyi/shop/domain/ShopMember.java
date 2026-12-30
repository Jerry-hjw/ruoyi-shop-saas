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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 【请填写功能名称】对象 shop_member
 *
 * @author ruoyi
 * @date 2021-03-04
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member")
@KeySequence(value = "seq_shop_member")
public class ShopMember implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Excel(name = "会员编号",sort = 1)
    @TableId(value = "id")
    private Long id;

    /**
     * 会员等级
     */
    @Excel(name = "会员等级",sort = 6,readConverterExp = "1=白银会员,2=铂金会员,3=钻石会员,4=荣耀会员,5=尊享会员,12=黄金会员,13=普通会员")
    private Long memberLevelId;

    /**
     * 用户名
     */
    @Excel(name = "用户名",sort = 1)
    private String username;

    /**
     * 密码
     */
//    @Excel(name = "密码")
    private String password;

    /**
     * 昵称
     */
    @Excel(name = "昵称",sort = 4)
    private String nickname;

    /**
     * 手机号码
     */
    @Excel(name = "手机号码",sort = 3)
    private String phone;

    /**
     * 帐号启用状态:0->禁用；1->启用
     */
//    @Excel(name = "帐号启用状态" , readConverterExp = "0=禁用,1=启用")
    private Integer status;

    /**
     * 注册时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "注册时间",sort = 9,dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 头像
     */
//    @Excel(name = "头像")
    private String icon;

    /**
     * 性别：0->未知；1->男；2->女
     */
    @Excel(name = "性别" , readConverterExp = "0=未知,1=男,2=女",sort = 5)
    private Integer gender;

    /**
     * 生日
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date birthday;

    /**
     * 所做城市
     */
    private String city;

    /**
     * 职业
     */
    private String job;

    /**
     * 个性签名
     */
    private String personalizedSignature;

    /**
     * 用户来源
     */
    private Integer sourceType;

    /**
     * 积分
     */
    private Long integration;

    /**
     * 成长值
     */
    private Long growth;

    /**
     * 剩余抽奖次数
     */
    private Long luckeyCount;

    /**
     * 历史积分数量
     */
    private Long historyIntegration;

    /**
     * 分销商ID
     */
    private Long distributorId;

    /**
     * 最后登陆时间
     */
    private Date loginTime;

    /**
     * 电话号码区号
     */
    @Excel(name = "区号",sort = 2)
    private String areaCode;

    /**
     * 推荐码
     */
    private String referralCode;

    //分销商名字
    @TableField(exist = false)
    @Excel(name="分销商",sort = 7)
    private String distributorName;

    @TableField(exist = false)
    private String commission;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 证件类型
     */
    private Integer cardType;

    /**
     * 证件号码
     */
    private String cardNumber;

    /**
     * 提货密码
     */
    private String takeDeliveryPassword;

    /**
     * 查看提货密码时是否需要输入提货密码：0.否 1.是
     */
    private Integer isTakePasswordByQrcode;

    /**
     * 申请提货时是否需要输入提货密码：0.否 1.是
     */
    private Integer isTakePasswordByDelivery;

    /**
     * 是否支持手动认证
     */
    private Integer isManualInput;

    @TableField(exist = false)
    private Boolean disabled;

    /** 加盟商id */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long franchiseeId;

    /**
     * 是否为月结会员：0.否 1.是
     */
    @Excel(name = "月结会员" , readConverterExp = "0=否,1=是",sort = 5)
    private Integer isMonthly;

    /**
     * 有效金额
     */
    @TableField(exist = false)
    private BigDecimal distributorAvailableAmount;

    /**
     * 属于哪个促销员
     */
    private String belongPromoterId;

    //促销员ID
    private String promoterId;

    //促销员名字
    @TableField(exist = false)
    @Excel(name="促销员",sort = 8)
    private String  promoterName;

    //设备类型,1-iOS,2-Android
    private int deviceType;

    //设备token
    private String deviceToken;

    //是否为Google FCM 推送 "0-否， 1-是"
    private int isGooglePlay;

}
