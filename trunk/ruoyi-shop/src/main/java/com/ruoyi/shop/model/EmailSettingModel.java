package com.ruoyi.shop.model;

import lombok.Data;

@Data
public class EmailSettingModel {

    private String domesticBankEmail;

    private String overseasBankEmail;

    private String distributorEmail;

    private String refundEmail;

    private String distributorWithdrawEmail;

    private String paymentCompletedDeliveryNoticeEmail;
}
