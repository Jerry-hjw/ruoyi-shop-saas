package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopMonthlySettlePayTypeModel {

    /**
     * 交易：TRADE
     * 退款：REFUND
     */
    private String type;

    /**
     * 银联UPOP
     */
    private BigDecimal __REDACTED_BRAND__;

    /**
     * 现金
     */
    private BigDecimal bank;

    /**
     * 支票
     */
    private BigDecimal cheque;

}
