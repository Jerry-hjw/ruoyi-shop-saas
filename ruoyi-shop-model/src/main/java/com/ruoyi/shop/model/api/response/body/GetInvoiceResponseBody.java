package com.ruoyi.shop.model.api.response.body;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.util.Date;

@Data
public class GetInvoiceResponseBody extends ResponseBody {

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

    private Integer billStatus;

    private String billRemark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date billTime;

    private String billContent;
}
