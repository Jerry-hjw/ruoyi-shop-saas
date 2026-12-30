package com.ruoyi.shop.model.order;

import lombok.Data;

@Data
public class MemberAddressModel {

    private Long memberReceiveAddressId;

    private String name;

    private String phoneNumber;

    private String region;

    private String detailAddress;

    private Integer defaultStatus;

}
