package com.ruoyi.shop.model.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.util.Date;

@Data
public class DistributorOrderModel {

    @Excel(name = "订单编号")
    private String orderSn;

    @Excel(name = "提交时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "用户帐号")
    private String memberUsername;

    @Excel(name = "幣種")
    private String currency;

    @Excel(name = "订单总金额")
    private String totalAmount;

    @Excel(name = "分销商等级")
    private String distributorRank;

    @Excel(name = "分销商名称")
    private String distributorName;

    @Excel(name = "预计佣金")
    private String distributorProfit;

    @Excel(name = "实际佣金")
    private String actualRefund;

    @Excel(name = "是否退款", readConverterExp = "0=否,1=是")
    private Integer returnStatus;

    @Excel(name = "订单状态", dictType = "order_status")
    private Integer status;

    @Excel(name = "结算状态", readConverterExp = "0=待结算,1=已结算,2=无需结算,3=已退回")
    private Integer settlementStatus;

    @Excel(name = "结算时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTime;

}
