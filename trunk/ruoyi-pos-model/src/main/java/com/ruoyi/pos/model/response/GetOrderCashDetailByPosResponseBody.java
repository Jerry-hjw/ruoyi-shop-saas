package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosOrderItemListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * GetWarehouseResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetOrderCashDetailByPosResponseBody extends ResponseBody {

    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "支付方式")
    private Integer payType;

    @ApiModelProperty(value = "支付方式")
    private Integer orderStatus;

    @ApiModelProperty(value = "销售时间（年-月-日 时:分:秒）")
    private String saleTime;

    @ApiModelProperty(value = "商品数量")
    private Long productCount;

    @ApiModelProperty(value = "订单金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "实付金额")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "积分抵扣金额")
    private BigDecimal integrationAmount;

    @ApiModelProperty(value = "优惠券抵扣金额")
    private BigDecimal couponAmount;

    @ApiModelProperty(value = "会员折扣抵扣金额")
    private BigDecimal memberDiscountAmount;

    @ApiModelProperty(value = "mop支付金额")
    private BigDecimal mopPrice;

    @ApiModelProperty(value = "hkd支付金额")
    private BigDecimal hkdPrice;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "终端编号")
    private String terminalNumber;

    @ApiModelProperty(value = "操作员名称")
    private String operatorName;

    @ApiModelProperty(value = "商品列表")
    private List<PosOrderItemListModel> posOrderItemListModelList;

    @ApiModelProperty(value = "是否为月结会员", example = "是否为月结会员：0.否 1.是")
    private Integer isMonthly;

    @ApiModelProperty(value = "是否月结(0:否、1:是)")
    private Integer isMonthlySettlement;

}
