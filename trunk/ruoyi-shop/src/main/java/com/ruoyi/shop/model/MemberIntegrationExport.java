package com.ruoyi.shop.model;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.util.Date;

@Data
public class MemberIntegrationExport {

    @Excel(name = "会员名")
    private String username;

    @Excel(name = "手机号")
    private String phone;

    @Excel(name = "可用积分")
    private String integration;

    @Excel(name = "累计获取积分")
    private String historyIntegration;

    @Excel(name = "会员注册时间",dateFormat = "yyyy-MM-dd")
    private Date createTime;


}
