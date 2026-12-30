package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单对象 shop_order
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_order")
@KeySequence(value = "seq_shop_order")
public class ShopOrder implements Serializable {

private static final long serialVersionUID=1L;

    /**
     * 邮费券抵扣金额
     */
    private BigDecimal ShippingCouponAmount;

    /**
     * 会员等级抵扣
     */
    private BigDecimal memberDiscountAmount;

    private Long couponHistoryId;

    /** 订单id */
    @TableId(value = "id")
    private Long id;

    /** $column.columnComment */
//    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Long memberId;

    /** $column.columnComment */
//    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Long couponId;

    /** 订单编号 */
    @Excel(name = "订单编号")
    private String orderSn;

    /** 提交时间 */
    @Excel(name = "提交时间",dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 用户帐号 */
    @Excel(name = "用户帐号")
    private String memberUsername;

    /** 订单总金额 */
    @Excel(name = "订单总金额")
    private BigDecimal totalAmount;

    /** 应付金额（实际支付金额） */
//    @Excel(name = "应付金额" , readConverterExp = "实=际支付金额")
    private BigDecimal payAmount;


    /** 运费金额 */
//    @Excel(name = "运费金额")
    private BigDecimal freightAmount;

    /** 促销优化金额（促销价、满减、阶梯价） */
//    @Excel(name = "促销优化金额" , readConverterExp = "促=销价、满减、阶梯价")
    private BigDecimal promotionAmount;

    /** 积分抵扣金额 */
//    @Excel(name = "积分抵扣金额")
    private BigDecimal integrationAmount;

    /** 优惠券抵扣金额 */
//    @Excel(name = "优惠券抵扣金额")
    private BigDecimal couponAmount;

    /** 管理员后台调整订单使用的折扣金额 */
//    @Excel(name = "管理员后台调整订单使用的折扣金额")
    private BigDecimal discountAmount;

    /** 支付方式：0-&gt;未支付；1-&gt;支付宝；2-&gt;微信 */
    @Excel(name = "支付方式" , readConverterExp = "0=未支付,1=支付宝,2=微信")
    private Integer payType;

    /**  PC(0, "PC"),
     APP(1, "H5"),
     OFFLINE(2, "线下销售")\
     */
    @Excel(name = "订单来源", readConverterExp = "0=订单,1=app订单,2=线下销售")
    private Integer sourceType;

    /** 订单状态：0-&gt;待付款；1-&gt;待发货；2-&gt;已发货；3-&gt;已完成；4-&gt;已关闭；5-&gt;无效订单 */
    @Excel(name = "订单状态",readConverterExp = "0=待付款,1=待发货,2=已发货,3=已完成,4=已关闭,5=无效订单")
    private Integer status;

    /**
     * 订单完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeTime;

    /**
     * 订单结算时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTime;

    /** 订单类型：0-&gt;正常订单；1-&gt;秒杀订单 */
//    @Excel(name = "订单类型：0-&gt;正常订单；1-&gt;秒杀订单")
    private Integer orderType;

    /** 物流公司(配送方式) */
//    @Excel(name = "物流公司(配送方式)")
    private String deliveryCompany;

    /** 物流单号 */
//    @Excel(name = "物流单号")
    private String deliverySn;

    /** 自动确认时间（天） */
//    @Excel(name = "自动确认时间" , readConverterExp = "天=")
    private Long autoConfirmDay;

    /** 抵扣的积分 */
//    @Excel(name = "抵扣的积分")
    private Long integration;

    /** 可以活动的成长值 */
//    @Excel(name = "可以活动的成长值")
    private Long growth;

    /** 活动信息 */
//    @Excel(name = "活动信息")
    private String promotionInfo;

    /** 发票类型：0-&gt;不开发票；1-&gt;电子发票；2-&gt;纸质发票 */
//    @Excel(name = "发票类型：0-&gt;不开发票；1-&gt;电子发票；2-&gt;纸质发票")
    private Integer billType;

    /** 发票抬头 */
//    @Excel(name = "发票抬头")
    private String billHeader;

    /** 发票内容 */
//    @Excel(name = "发票内容")
    private String billContent;

    /** 收票人电话 */
//    @Excel(name = "收票人电话")
    private String billReceiverPhone;

    /** 收票人邮箱 */
//    @Excel(name = "收票人邮箱")
    private String billReceiverEmail;

    /** 收货人姓名 */
//    @Excel(name = "收货人姓名")
    private String receiverName;

    /** 收货人电话 */
//    @Excel(name = "收货人电话")
    private String receiverPhone;

    /** 收货人邮编 */
//    @Excel(name = "收货人邮编")
    private String receiverPostCode;

    /** 省份/直辖市 */
//    @Excel(name = "省份/直辖市")
    private String receiverProvince;

    /** 城市 */
//    @Excel(name = "城市")
    private String receiverCity;

    /** 区 */
//    @Excel(name = "区")
    private String receiverRegion;

    /** 详细地址 */
//    @Excel(name = "详细地址")
    private String receiverDetailAddress;

    /** 订单备注 */
//    @Excel(name = "订单备注")
    private String note;

    /** 确认收货状态：0-&gt;未确认；1-&gt;已确认 */
//    @Excel(name = "确认收货状态：0-&gt;未确认；1-&gt;已确认")
    private Integer confirmStatus;

    /** 删除状态：0-&gt;未删除；1-&gt;已删除 */
//    @Excel(name = "删除状态：0-&gt;未删除；1-&gt;已删除")
    private Integer deleteStatus;

    /** 该订单获得的积分 */
//    @Excel(name = "该订单获得的积分")
    private Long gainIntegration;

    /** 支付时间 */
//    @Excel(name = "支付时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    /** 发货时间 */
//    @Excel(name = "发货时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deliveryTime;

    /** 确认收货时间 */
//    @Excel(name = "确认收货时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date receiveTime;

    /** 评价时间 */
//    @Excel(name = "评价时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date commentTime;

    /** 修改时间 */
//    @Excel(name = "修改时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifyTime;

    /** 商品仓库类型 */
    @Excel(name = "仓库类型",readConverterExp = "0=保税仓,1=国内仓,2=海外仓")
    private Integer warehouseType;

//    @Excel(name = "运单信息")
    private String waybillNumber;

    /**
     * 标志是否部分退款 0 全额退款，1部分退款
     */
    private String isPartDelivery;

    /**
     * 收款凭证（图片）
     */
    private String receiptVoucher;

    /**
     * 实际到账金额
     */
    private BigDecimal actualReceivedAmount;

    /**
     * 支付单号（与支付机构交互的流水号）
     */
    private String channelOrderNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date billTime;

    /**
     * 发货单表
     */
    @TableField(exist = false)
    private List<ShopOrderDelivery> shopOrderDeliveryList;

    @TableField(exist = false)
    private String beginTime;

    @TableField(exist = false)
    private Date completeTimeBegin;

    @TableField(exist = false)
    private Date completeTimeEnd;

    @TableField(exist = false)
    private Date settleTimeBegin;

    @TableField(exist = false)
    private Date settleTimeEnd;

    /** 结束时间 */
    @TableField(exist = false)
    private String endTime;

    private BigDecimal billTaxRate;

    private BigDecimal billAmount;

    private String billRemark;

    private Integer billStatus;

    private Long distributorId;

    private Integer settlementStatus;

    private BigDecimal tax;

    private BigDecimal tariff;

    private BigDecimal valueAddedTax;

    private BigDecimal exciseTax;

    private BigDecimal unitCost;

    private String areaCode;

    /**退货状态*/
    @Excel(name = "仓库类型",readConverterExp = "0=全部退货,1=部分退货")
    private Integer refundType;

    private String initalRequest;

    private String initalResponse;

    private Boolean isPlaceOrder;

    private String payUrl;

    private String applyToCustomsId;
    /**
     * 报关状态
     */
    private Integer applyToCustomsState;

    private String applyToCustomsResponseMessage;

    private BigDecimal channelTransAmount;

    private String outOrderId;

    private String refundMerReferenceId;

    private Integer isReturnFreight;

    private Date returnFreightTime;

    private String subOrderId;

    private String merReferenceId;

    private String userName;

    private String idCardNo;

    private BigDecimal distributorProfit;

    private BigDecimal secondDistributorProfit;

    private Integer commentStatus;

    /** 提货地址 */
    private String takeArea;

    private String billEnterpriseAddress;

    private String billEnterpriseTelephone;

    private String billDepositBank;

    private String billDepositAccount;

    private String billTax;

    @TableField(exist = false)
    private String billHeaderType;

    @TableField(exist = false)
    private String billHeaderContent;

    private String remittanceOrderNo;

    private String remittanceBankAccount;

    private BigDecimal remittanceAmount;

    private String remittanceCertificate;

    /**
     * 是否售后处理中
     */
    private Integer isAfterSaleServiceProcessing;

    /** 仓库id */
    private Long warehouseId;

    /** 是否揽收 **/
    private Integer signStatus;

    private Long shopKycInfoId;

    /**
     * 银行卡类型
     */
    private Integer bankType;

    /**
     * 银行卡号码
     */
    private String bankAccount;
    /**
     * 证件类型
     */
    private Integer cardType;
    /**
     * 二级分销商ID
     */
    private Long secDistributorId;

    /**
     * 实际佣金（一级分销商）
     */
    /**
     * POS机id
     */
    private Long posId;

    /**
     * 操作员id
     */
    private Long operatorId;

    /**
     * 收据图片
     */
    private String receiptPic;

    /**
     * 日结时间
     */
    private Date dailySettlementTime;

    /**
     * 是否日结(0:否、1:是)
     */
    private Integer isDailySettlement;

    /**
     * 是否月结(0:否、1:是)
     */
    private Integer isMonthlySettlement;

    @TableField(exist = false)
    private BigDecimal actualRefund;

    /**
     * 实际佣金（二级分销商）
     */
    @TableField(exist = false)
    private BigDecimal secondDistributorCommission;

    @TableField(exist = false)
    //0没有退款 1退款
    private Integer returnStatus = 0;

    @TableField(exist = false)
    private String warehouseName;

    /**
     * 分销商等级
     */
    @TableField(exist = false)
    private Integer distributorRank;

    /**
     * 分销商名称
     */
    @TableField(exist = false)
    private String distributorName;

    /**
     * 用户注册手机号
     */
    @TableField(exist = false)
    private String memberPhone;

    private Integer isPushWarehouse;

    /**
     * mop支付金额
     */
    private BigDecimal mopPrice;

    /**
     * hkd支付金额
     */
    private BigDecimal hkdPrice;

    /**
     * 是否为到店支付
     */
    private Integer isPayAtTheStore;

    /**
     * 供应商进货价（订单内商品所有相加）
     */
//    private BigDecimal supplierInPriceTotal;

    /**
     * 供应商ID
     */
//    private Long supplierId;

    private Integer allianceSettleStatus;

    private Integer allianceSettleStatusDistrict;

    private Integer allianceSettleStatusProvince;

    /**
     * 加盟商ID
     */
    private Long franchiseeId;

    /**
     * 促销人员Id
     */
    private String promoterId;

    /**
     * 销售点 ID
     *线下销售的订单 下单时，记录销售点ID
     */
    private Long salespointId;

    /**
     * 销售点类型
     *线下销售的订单 下单时，记录销售点类型
     */
    @TableField(exist = false)
    private Integer salesPointType;

    /**
     * 子仓库 ID
     * 线下销售的订单 下单时，记录子仓库ID
     * 不是线下销售的单，出仓时，记录子仓库ID
     */
    private Long warehouseSubId;

    @TableField(exist = false)
    private Long accountId;

    /**
     * 手续费
     */
    private BigDecimal chargeAmount;
}
