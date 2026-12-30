package com.ruoyi.shop.model;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettleTotal;
import lombok.Data;

import java.io.Serializable;

/**
 * 加盟商月结（总）对象 shop_alliance_rebate_monthly_settle_total
 *
 * @author ruoyi
 * @date 2022-01-10
 */
@Data
public class ShopAllianceRebateMonthlySettleTotalModel extends ShopAllianceRebateMonthlySettleTotal implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "审批人", sort = 70)
    private String checkerName;

    @Excel(name = "月结月份", width = 30, sort = 30)
    private String settleMonthString;

}
