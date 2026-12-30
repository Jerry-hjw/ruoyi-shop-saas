package com.ruoyi.shop.form;

import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 加盟商月结Model
 */
@Data
public class ShopAllianceRebateMonthlySettleForm extends ShopAllianceRebateMonthlySettle implements Serializable {

    private static final long serialVersionUID = 1L;

    private String franchiseeName;

    private Long oldSettleId;

    private Date beginTime;

    private Date endTime;

}
