package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PosOrderListModel {

    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "销售时间（年-月-日 时:分:秒）")
    private String saleTime;

    @ApiModelProperty(value = "商品数量")
    private Long productCount;

    @ApiModelProperty(value = "订单金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "实付金额")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "mop支付金额")
    private BigDecimal mopPrice;

    @ApiModelProperty(value = "hkd支付金额")
    private BigDecimal hkdPrice;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "是否已日结",example = "是否已日结(0:否、1:是)")
    private Integer isDailySettlement;

    @ApiModelProperty(value = "订单状态")
    private Integer orderStatus;

    @ApiModelProperty(value = "支付类型")
    private Integer payType;
}
