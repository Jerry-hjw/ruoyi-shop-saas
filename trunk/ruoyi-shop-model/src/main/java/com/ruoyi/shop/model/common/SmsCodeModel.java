package com.ruoyi.shop.model.common;

import lombok.Data;

import java.util.Date;

@Data
public class SmsCodeModel {

    //短信验证码
    private String smsCode;

    //短信发送时间
    private Date sendTime;

    //联动支付用到的银行
    private String prevBank;

    //功能类型 0：登录 1：注册 2：忘记密码 3：pos机验证会员信息 4:SMC添加销售员
    private Integer type;
}
