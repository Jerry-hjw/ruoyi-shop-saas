package com.ruoyi.shop.model;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import lombok.Data;

import java.io.Serializable;

/**
 * 加盟商月结Model
 *
 */
@Data
public class ShopAllianceRebateMonthlySettleShowModel extends ShopAllianceRebateMonthlySettle implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "加盟商", sort = 10)
    private String franchiseeName;

//    @Excel(name = "月结周期", sort = 20, width = 30) '{{$fe: modelList t.franchiseeType
    private String settleMonthWithin;

    @Excel(name = "基本分润比例", sort = 40)
    private String baseProfitPercentString;

    @Excel(name = "超额分润比例", sort = 50)
    private String superProfitPercentString;

    @Excel(name = "结算时间", sort = 65, width = 20)
    private String createTimeString;

    private String location;

    private String bankName;

    private String bankAccountNo;

    private Integer franchiseeType;

    private String franchiseeTypeString;

}
