package com.ruoyi.shop.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.util.Date;

@Data
public class WarehouseDeliveryExportModel {


    /** 订单id */
    @TableId(value = "id")
    private Long id;

    /** 订单编号 */
    @Excel(name = "订单编号")
    private String orderSn;

    /** 收货人姓名 */
    @Excel(name = "收货人姓名")
    private String receiverName;

    /** 收货人电话 */
    @Excel(name = "收货人电话")
    private String receiverPhone;

    /** 省份/直辖市 */
    @Excel(name = "收货地址")
    private String receiver;

    /** 提交时间 */
    @Excel(name = "下单时间",dateFormat="yyyy-MM-dd hh:mm:ss")
    private Date createTime;


    /** 应付金额（实际支付金额） */
//    @Excel(name = "实付金额" , readConverterExp = "实=际支付金额")
    private String payAmount;


    /** 订单状态：0-&gt;待付款；1-&gt;待发货；2-&gt;已发货；3-&gt;已完成；4-&gt;已关闭；5-&gt;无效订单 */
    @Excel(name = "订单状态")
    private String status;

    /** 物流公司(配送方式) */
    @Excel(name = "快递公司")
    private String deliveryCompany;

    /** 物流单号 */
    @Excel(name = "物流单号")
    private String deliverySn;









}
