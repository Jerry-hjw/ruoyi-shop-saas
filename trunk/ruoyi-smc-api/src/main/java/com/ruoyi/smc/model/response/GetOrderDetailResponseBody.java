package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcOrderDetailProductModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * GetOrderDetailResponseBody
 */
@Data
public class GetOrderDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "id", example = "1")
    private Long id;

    @ApiModelProperty(value = "订单编号", example = "00001")
    private String orderSn;

    @ApiModelProperty(value = "订单状态", example = "（0待付款 1待发货 2已发货 3已收货 4已取消 5已完成 6已退款）")
    private Integer status;

    @ApiModelProperty(value = "下单时间", example = "2020-03-09 16:25:04")
    private String paymentTime;

    @ApiModelProperty(value = "支付方式", example = "支付方式（0未支付 1支付宝 2微信 3银行汇款")
    private Integer payType;

    @ApiModelProperty(value = "商品仓库类型", example = "（0保税仓 1海内仓 2海外仓）")
    private Integer warehouseType;

    @ApiModelProperty(value = "会员账号名称")
    private String memberName;

    @ApiModelProperty(value = "手机号码", example = "10086")
    private String phone;

    @ApiModelProperty(value = "佣金", example = "100.00")
    private BigDecimal distributorProfit;

    @ApiModelProperty(value = "实际支付价格", example = "8848.00")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "商品总价", example = "8848.00")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "运费", example = "100.00")
    private BigDecimal freightAmount;

    @ApiModelProperty(value = "税费", example = "100.00")
    private BigDecimal taxAmount;

    @ApiModelProperty(value = "运费优惠金额", example = "50.00")
    private BigDecimal shippingCouponAmount;

    @ApiModelProperty(value = "优惠券抵扣金额", example = "50.00")
    private BigDecimal couponAmount;

    @ApiModelProperty(value = "积分抵扣金额", example = "50.00")
    private BigDecimal integrationAmount;

    @ApiModelProperty(value = "会员等级折扣金额", example = "8848.00")
    private BigDecimal memberDiscountAmount;

    @ApiModelProperty(value = "商品备注")
    private String note;

    @ApiModelProperty(value = "佣金等级",example = "1 - 一级, 2 - 二级")
    private Integer commissionLevel;

    @ApiModelProperty(value = "商品信息")
    private List<SmcOrderDetailProductModel> orderDetailProducts = new ArrayList<>();
}
