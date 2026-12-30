package com.ruoyi.pay.sdk.wx.model;

import lombok.Data;

import java.util.Date;

@Data
public class WxToken {

    /**
     * 凭证
     */
    private String accessToken;

    /**
     * 有效期: 秒
     */
    private Integer expiresIn;


    /**
     * 其他信息
     */
    private String other;

    /**
     * 更新时间
     */
    private Date updateTime;

}
