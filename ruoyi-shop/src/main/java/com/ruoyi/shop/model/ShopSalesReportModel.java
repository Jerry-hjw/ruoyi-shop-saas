package com.ruoyi.shop.model;

import com.ruoyi.shop.model.ex.ShopCommoditySalesDetailExModel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ShopSalesReportModel {

    //~~~~~~~~~~~~~查询参数~~~~~~~~~~~//
    //报表类型
    private Integer reportType;

    //起始时间
    private Date timeLimitBeginTime;

    //结束时间
    private Date timeLimitEndTime;
    //~~~~~~~~~~~~~查询参数~~~~~~~~~~~//

    //~~~~~~~~~~~~~结果集参数~~~~~~~~~//

    //线上消费总金额
    private BigDecimal totalOnlineSpend;

    //线上退款总额
    private BigDecimal totalOnlineRefund;

    //线下消费总金额
    private BigDecimal totalOfflineSpend;

    //线下退款总额
    private BigDecimal totalOfflineRefund;

    //日结单编号
    private String dailyStatementSn;

    //结算日期
    private String settlementDateStr;

    //销售点
    private String salePoint;

    //交易总金额
    private BigDecimal totalAmount;

    //订单来源
    private Integer[] sourceTypes;

    //支付方式
    private Integer[] payTypes;

    //是否为到店支付
    private Integer isPayAtTheStore;

    //订单list
    private List<ShopOrderReportModel> shopOrderReportList;

    //线上支付方式list
    private List<ShopPayTypeReportModel> onlinePayTypeList;

    //线下支付方式list
    private List<ShopPayTypeReportModel> offlinePayTypeList;

    // 商品销售明细list
    private List<ShopCommoditySalesDetailExModel> commoditySalesDetailList;
}
