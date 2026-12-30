package com.ruoyi.shop.model;

import lombok.Data;

@Data
public class ShopOrderFormModel {

    private Long id;

    private String billHeader;

    private String billHeaderType;

    private String receiverName;

    private String billReceiverPhone;

    private String billReceiverEmail;

    private Integer billStatus;

    private String billRemark;

    private String billType;

    private String billTax;

    private String billEnterpriseAddress;

    private String billEnterpriseTelephone;

    private String billDepositBank;

    private String billDepositAccount;
}
