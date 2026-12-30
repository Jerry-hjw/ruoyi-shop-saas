package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class WebIndexModel {

    //今日订单总数
    private Integer todayOrder;

    //今日销售总额
    private BigDecimal todaySaleAmount;

    //昨日销售总额
    private BigDecimal yesterdaySaleAmount;

    //待付款订单
    private Integer waitPayOrder;

    //已完成订单
    private Integer finalOrder;

    //待确认收货订单
    private Integer waitConfirmedReceive;

    //待发货订单
    private Integer waitConfirmedDeliver;

    //待处理退款申请
    private Integer waitHandleRefundApply;

    //已发货订单
    private Integer deliveredOrder;

    private Integer waitingProcessingOrderTotal;

    //待处理退货订单
    private Integer waitHandleReturn;

    //商品已下架
    private Integer offShelfProduct;

    //商品已上架
    private Integer putOnProduct;

    //商品库存紧张
    private Integer stockNervousProduct;

    //商品全部商品
    private Integer allProduct;

    //今日新增会员
    private Integer todayNewMember;

    //昨日新增会员
    private Integer yesterdayNewMember;

    //本月新增会员
    private Integer monthNewMember;

    //会员总数
    private Integer allMember;

    //本月订单总数
    private Integer monthOrder;

    //本月订单总数同比上月
    private String monthOrderCompare;

    //本周订单总数
    private Integer weekOrder;

    //本周订单总数同比上周
    private String weekOrderCompare;

    //本月销售总额
    private BigDecimal monthSaleAmount;

    //本月销售总额同比上月
    private String monthSaleAmountCompare;

    //本周销售总额
    private BigDecimal weekSaleAmount;

    //本周销售总额同比上周
    private String weekSaleAmountCompare;

    //订单统计
    List<OrderStaticModel> orderStatic;

    //待处理提货出仓
    private Integer outOfWarehouse;

    //待处理提货退仓
    private Integer returnOfWarehouse;

    private Integer isShowData;



}
