package com.ruoyi.shop.form;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 加盟商月结（总）对象 shop_alliance_rebate_monthly_settle_total
 *
 * @author ruoyi
 * @date 2022-01-10
 */
@Data
public class ShopAllianceRebateMonthlySettleTotalForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long totalSettleId;

    private Integer status;

    private String settleSn;

    private Date beginTime;

    private Date endTime;

}
