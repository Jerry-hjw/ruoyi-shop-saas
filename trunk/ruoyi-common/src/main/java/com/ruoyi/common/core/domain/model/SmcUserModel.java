package com.ruoyi.common.core.domain.model;

import lombok.Data;
import java.io.Serializable;

@Data
public class SmcUserModel implements Serializable {

    //会员ID
    private Long id;

    // "区号"
    private String areaCode;

    //"手机号"
    private String phone;

    // userName
    private String userName;

    //密码
    private String password;

    //是否为销售员
    private boolean isPromoter;
}
