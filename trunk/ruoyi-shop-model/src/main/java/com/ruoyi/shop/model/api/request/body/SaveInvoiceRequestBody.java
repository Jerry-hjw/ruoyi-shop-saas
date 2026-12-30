package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

@Data
public class SaveInvoiceRequestBody extends RequestBody {

    private Long id;

    private Integer billType;

    private String billHeaderType;

    private String billHeaderContent;

    private String billReceiverPhone;

    private String billReceiverEmail;

    private String billEnterpriseAddress;

    private String billEnterpriseTelephone;

    private String billDepositBank;

    private String billDepositAccount;

    private String billTax;
}
