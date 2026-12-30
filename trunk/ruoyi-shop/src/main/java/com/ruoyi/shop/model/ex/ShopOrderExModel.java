package com.ruoyi.shop.model.ex;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ShopOrderExModel {

    @Excel(name = "订单编号")
    private String orderSn;

    @Excel(name = "订单来源", readConverterExp = "0=PC,1=H5,2=线下销售")
    private Integer sourceType;

    @Excel(name = "仓库类型",readConverterExp = "0=保税仓,1=国内仓,2=海外仓")
    private Integer warehouseType;

    /**
     * 具体仓库
     */
    @Excel(name = "具体仓库")
    private String warehouseName;

    @Excel(name = "销售点")
    private String salesPointName;

    //@Excel(name = "子仓库")
    private String warehouseSubName;

    /**
     * 支付单号（与支付机构交互的流水号）
     */
    @Excel(name = "支付流水号")
    private String channelOrderNo;

    @Excel(name = "支付方式" , readConverterExp = "0=未支付,1=支付宝,2=微信,3=银行汇款,4=联动支付-收银台,5=联动支付-微信公众号支付," +
            "6=联动支付-银行卡支付,7=银联UPOP,8=现金,9=银行卡,10=支票,11=ICBCepay,12=Mpay," +
            "13=VISA,14=MASTER,15=Uepay,16=BOCpay,17=澳門通咭,18=月結,19=银联,20=联动支付-微信公众号支付（国内）," +
            "21=银联商务-微信支付,22=银联商务-云闪付支付")
    private Integer payType;

    @Excel(name = "订单状态",dictType = "order_status")
    private Integer status;

    /**
     * 退款状态
     */
    @Excel(name = "退款状态",readConverterExp = "0=审核中,1=审核通过,2=商品寄回,3=审核拒绝,4=退款失败,5=退款成功,6=待退款")
    private Integer refundStatus;

    /** 发货状态 */
    @Excel(name = "发货状态",readConverterExp = "7=待发货,8=已发货,9=已收货,10=已取消,11=发货中,21=已捡货,22=已打包,23=已发运")
    private Integer deliveryStatus;

    /** 用户帐号 */
    @Excel(name = "用户帐号")
    private String memberUsername;

    /** 用户手机号 */
    @Excel(name = "用户手机号")
    private String memberPhone;

    @Excel(name = "收件人姓名")
    private String receiverName;

    @Excel(name = "收件人手机号")
    private String receiverPhone;

    @Excel(name = "省")
    private String receiverProvince;

    @Excel(name = "市")
    private String receiverCity;

    @Excel(name = "区")
    private String receiverRegion;

    @Excel(name = "详细地址")
    private String receiverDetailAddress;

    @Excel(name = "订单备注")
    private String note;

    /** 购买数量 */
    @Excel(name = "购买数量")
    private Long productQuantity;

    @Excel(name = "商品总额")
    private BigDecimal totalAmount;

    @Excel(name = "优惠券金额")
    private BigDecimal couponAmount;

    @Excel(name = "会员等级折扣金额")
    private BigDecimal memberDiscountAmount;

    @Excel(name = "积分抵扣")
    private BigDecimal integrationAmount;

    @Excel(name = "运费")
    private BigDecimal freightAmount;

    @Excel(name = "税费")
    private BigDecimal tax;

    @Excel(name = "手续费")
    private BigDecimal chargeAmount;

    @Excel(name = "实付金额")
    private BigDecimal payAmount;

    @Excel(name = "退款金额")
    private BigDecimal returnAmount;

    @Excel(name = "一级预计返佣")
    private BigDecimal distributorProfit;

    @Excel(name = "一级实际返佣")
    private BigDecimal distributorActualProfit;

    @Excel(name = "二级预计返佣")
    private BigDecimal secDistributorProfit;

    @Excel(name = "二级实际返佣")
    private BigDecimal secDistributorActualProfit;


    @Excel(name = "佣金结算状态",readConverterExp = "0=待结算,1=已结算,2=无需结算,3=已退回")
    private Integer settlementStatus;

    @Excel(name = "创建时间",dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "支付时间",dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    @Excel(name = "发货时间",dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deliveryTime;

    @Excel(name = "完成时间",dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date commentTime;

    @Excel(name = "分销商/加盟商")
    private String distributorName;

    @Excel(name = "二级分销商")
    private String secDistributorName;

    @Excel(name = "销售员")
    private String promoterName;

}
