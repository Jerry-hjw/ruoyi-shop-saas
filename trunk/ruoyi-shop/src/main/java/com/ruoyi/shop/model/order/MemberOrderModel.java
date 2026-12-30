package com.ruoyi.shop.model.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.util.Date;

@Data
public class MemberOrderModel {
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

    @Excel(name = "订单状态", readConverterExp = "0=待付款,1=待发货,2=已发货,3=已收货,4=已取消,5=已完成,6=已退款")
    private Integer status;

    @Excel(name = "结算状态", readConverterExp = "0=待结算,1=已结算,2=无需结算,3=已退回")
    private Integer settlementStatus;
}
