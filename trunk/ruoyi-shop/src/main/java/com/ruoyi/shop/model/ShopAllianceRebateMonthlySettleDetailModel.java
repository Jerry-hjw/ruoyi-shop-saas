package com.ruoyi.shop.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 加盟商月结清算详情对象 shop_alliance_rebate_monthly_settle_detail
 *
 * @author ruoyi
 * @date 2022-01-04
 */
@Data
public class ShopAllianceRebateMonthlySettleDetailModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private String orderSn;

    private Integer sourceType;
    private String sourceTypeString;

    private Integer payType;
    private String payTypeString;

    private Integer status;
    private String statusString;

    private BigDecimal totalAmount;

    private BigDecimal discountRate;
    private String discountRateString;

    private BigDecimal couponAmount;

    private BigDecimal integrationAmount;

    private BigDecimal payAmount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    private String createTimeString;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeTime;
    private String completeTimeString;

    private Integer refundType;
    private String refundTypeString;

    private BigDecimal returnAmount;

    private Long settleId;

}
