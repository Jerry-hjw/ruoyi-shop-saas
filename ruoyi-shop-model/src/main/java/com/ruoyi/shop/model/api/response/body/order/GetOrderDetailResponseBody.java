package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * PrivacyPolicyResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetOrderDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "id",example = "1")
    private Long id;

    @ApiModelProperty(value = "状态",example = "1")
    private Integer status;

    @ApiModelProperty(value = "创建时间",example = "2020-03-09 16:25:04")
    private String createTime;

    @ApiModelProperty(value = "支付时间",example = "2020-03-09 16:25:04")
    private String paymentTime;

    @ApiModelProperty(value = "实际支付价格",example = "8848.00")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "商品总价",example = "8848.00")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "优惠券金额",example = "8848.00")
    private BigDecimal couponAmount;

    @ApiModelProperty(value = "促销优化金额",example = "8848.00")
    private BigDecimal promotionAmount;

    @ApiModelProperty(value = "会员等级折扣金额",example = "8848.00")
    private BigDecimal memberDiscountAmount;

    @ApiModelProperty(value = "运费优惠金额",example = "8848.00")
    private BigDecimal shippingCouponAmount;

    @ApiModelProperty(value = "积分抵扣金额",example = "8848.00")
    private BigDecimal integrationAmount;

    @ApiModelProperty(value = "运费",example = "8848.00")
    private BigDecimal freightAmount;

    @ApiModelProperty(value = "税费",example = "8848.00")
    private BigDecimal taxAmount;

    @ApiModelProperty(value = "总购买数量",example = "1")
    private Long totalCount;

    @ApiModelProperty(value = "订单编号",example = "1")
    private String orderSn;

    @ApiModelProperty(value = "支付方式",example = "1")
    private Integer payType;

    @ApiModelProperty(value = "收货人",example = "1")
    private String receiverName;

    @ApiModelProperty(value = "收货城市",example = "1")
    private String receiverCity;

    @ApiModelProperty(value = "详细地址")
    private String receiverDetailAddress;

    @ApiModelProperty(value = "邮政编号")
    private String receiverPostCode;

    @ApiModelProperty(value = "收货地址",example = "1")
    private String address;

    @ApiModelProperty(value = "地址编号",example = "1")
    private String areaCode;

    @ApiModelProperty(value = "收货人电话号码",example = "1")
    private String receiverPhone;

    @ApiModelProperty(value = "物流信息",example = "1")
    private String deliveryCompany;

    private Integer warehouseType;

    @ApiModelProperty(value = "汇款单号",example = "123456")
    private String remittanceOrderNo;

    private Integer billType;

    @ApiModelProperty(value = "商品信息")
    private List<GetOrderListProductModel> getOrderListProductModels;
    @ApiModelProperty(value = "商品备注")
    private String note;

    private boolean isTakeDelivery;

    @ApiModelProperty(value = "退款状态")
    private Integer refundStatus;

    @ApiModelProperty(value = "订单来源")
    private Integer sourceType;

    @ApiModelProperty(value = "订单总佣金", example = "66.00")
    private BigDecimal commission;

    @ApiModelProperty(value = "手续费", example = "66.00")
    private BigDecimal chargeAmount;

}
