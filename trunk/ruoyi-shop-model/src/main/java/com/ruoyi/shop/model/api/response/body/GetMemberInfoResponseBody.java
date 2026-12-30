package com.ruoyi.shop.model.api.response.body;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class GetMemberInfoResponseBody extends ResponseBody {

    /**
     * ID
     */
    private Long id;

    /**
     * 会员等级
     */
    private Long memberLevelId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 帐号启用状态:0->禁用；1->启用
     */
    private Integer status;

    /**
     * 注册时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 头像
     */
    private String icon;

    /**
     * 性别：0->未知；1->男；2->女
     */
    private Integer gender;

    /**
     * 生日
     */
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
    private String areaCode;

    /**
     * 提货密码
     */
    private String takeDeliveryPassword;

    /**
     * 推荐码
     */
    private String referralCode;

    @TableField(exist = false)
    private String distributorName;

    @TableField(exist = false)
    private String commission;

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
}
