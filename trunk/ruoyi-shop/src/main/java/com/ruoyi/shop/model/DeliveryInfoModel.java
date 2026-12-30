package com.ruoyi.shop.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeliveryInfoModel implements Serializable {

    private String orderId;

    private String expressCompanyModel;
}
