package com.ruoyi.shop.model;

import lombok.Data;

@Data
public class NotifyTokenModel {
    private Long id;

    private String deviceToken;
    //设备类型,1-iOS,2-Android
    private int deviceType;
}
