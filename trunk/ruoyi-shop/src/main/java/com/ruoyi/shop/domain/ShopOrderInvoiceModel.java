package com.ruoyi.shop.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ShopOrderInvoiceModel {

    @Excel(name = "订单编号")
    private String orderSn;

    @Excel(name = "订单总额（元）")
    private BigDecimal totalAmount;

//    @Excel(name = "发票金额")
//    private BigDecimal billAmount;

    @Excel(name = "发票类型", readConverterExp = "0=不开发票,1=电子发票,2=纸质发票")
    private Integer billType;

    @Excel(name = "发票抬头")
    private String billHeader;

//    @Excel(name = "发票税率（%）")
//    private BigDecimal billTaxRate;

    @Excel(name = "开票状态", readConverterExp = "0=未开票,1=已开票")
    private Integer billStatus;

    @Excel(name = "下单时间",dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;



//    @Excel(name = "支付方式" , readConverterExp = "0=未支付,1=支付宝,2=微信")
//    private Integer payType;

//    @Excel(name = "订单来源", readConverterExp = "0=订单,1=app订单")
//    private Integer sourceType;

//    @Excel(name = "订单状态",readConverterExp = "0=待付款,1=待发货,2=已发货,3=已完成,4=已关闭,5=无效订单")
//    private Integer status;

    /** 订单类型：0-&gt;正常订单；1-&gt;秒杀订单 */
//    @Excel(name = "订单类型",readConverterExp = "0=正常订单,1=秒杀订单")
//    private Integer orderType;

    /** 发票类型：0-&gt;不开发票；1-&gt;电子发票；2-&gt;纸质发票 */


    /** 发票抬头 */

}
