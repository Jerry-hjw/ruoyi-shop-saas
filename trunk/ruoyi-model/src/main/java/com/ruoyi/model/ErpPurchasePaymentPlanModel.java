package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpPurchasePaymentPlan;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class ErpPurchasePaymentPlanModel extends ErpPurchasePaymentPlan implements Serializable {


    @Excel(name = "币种",sort = 40)
    private String currency;

    private BigDecimal fee;

    /**
    合计付款金额
     */
    private BigDecimal sumPrice;


    @Excel(name = "待付款金额",sort = 50)
    private BigDecimal unPayAmount;

    private String title;

    private Long supplierId;

    @Excel(name = "供应商",sort = 20)
    private String supplierName;


    //@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date planPayTimeBegin;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date planPayTimeEnd;


}
