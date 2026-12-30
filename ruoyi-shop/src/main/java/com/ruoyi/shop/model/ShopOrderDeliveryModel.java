package com.ruoyi.shop.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 发货单
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@Data
public class ShopOrderDeliveryModel implements Serializable {

    private Long orderId;

    @Excel(name = "发货单编号")
    private Long deliveryId;

    @Excel(name = "订单编号")
    private String orderSn;

    @Excel(name = "收货人姓名")
    private String receiverName;

    @Excel(name = "收货人手机号")
    private String receiverPhone;

    @Excel(name = "收货地址", width = 40)
    private String receiveAddress;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deliveryOrderCreateTime;

    @Excel(name = "快递公司", width = 30)
    private String deliveryCompany;

    @Excel(name = "快递单号", width = 30)
    private String deliverySn;

    @Excel(name = "发货单状态", readConverterExp = "7=待发货,8=已发货,9=已收货,10=已取消,21=已捡货,22=已打包,23=已发运")
    private Integer deliveryStatus;

    private String receiverPostCode;

    private String receiverProvince;

    private String receiverCity;

    private String receiverRegion;

    private String receiverDetailAddress;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderCreateTime;

    private String waybillNumber;

}
