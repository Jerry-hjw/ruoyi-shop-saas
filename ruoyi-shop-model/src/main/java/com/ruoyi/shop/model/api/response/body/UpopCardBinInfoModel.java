package com.ruoyi.shop.model.api.response.body;

import lombok.Data;

import java.util.Date;

@Data
public class UpopCardBinInfoModel {

    private String id;

    private Date createTime;

    private String deleteflag;

    private String issuerIin;

    private String issuerName;

    private String issuerNameCn;

    private String cardLevel;

    private String issuingRegion;

    private String cardProduct;

    private String reserved;

    private String binLength;

    private String bin;

    private String panLength;

    private String cardType;

    private String singleDualMessage;

    private String billingCurrency;

    private String transactionTypeSupported;

    private String transactionChannelSupported;

    private String networkOpended;

    private String bankCode;

    private Date updateTime;
}
