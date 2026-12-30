package com.ruoyi.shop.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class QuotationModel {

    private Long quotationId;

    private Long productId;

    /** 供应商id */
    private Long supplierId;

    /**原价 */

    private BigDecimal beforePrice;

    /** 报价 */

    private BigDecimal price;

    /**
     报价月份
     */
    private String  quotationMonth;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date validDate;


}
