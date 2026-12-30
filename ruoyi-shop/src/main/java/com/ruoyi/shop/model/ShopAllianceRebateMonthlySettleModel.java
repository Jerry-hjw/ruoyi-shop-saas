package com.ruoyi.shop.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 加盟商月结Model
 *
 */
@Data
public class ShopAllianceRebateMonthlySettleModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private Integer orderStatus;

    private Date orderPaymentTime;

    private Long franchiseeId;

    private Long orderReturnApplyId;

    private BigDecimal payAmount;

    private BigDecimal returnAmount;

    private Integer returnStatus;

    private Integer sourceType;

    private Integer isDailySettlement;

}
