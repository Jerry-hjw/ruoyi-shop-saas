package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosOrderItemListModel;
import com.ruoyi.pos.model.PosPayTypeSettlementModel;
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
public class GetDailySettlementDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "结算状态",example = "是否已日结(0:否、1:是)")
    private Integer isDailySettlement;

    @ApiModelProperty(value = "订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "支付总金额")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "终端编号")
    private String terminalNumber;

    @ApiModelProperty(value = "操作员名称")
    private String operatorName;

    @ApiModelProperty(value = "商品列表")
    private List<PosOrderItemListModel> posOrderItemListModelList;

    @ApiModelProperty(value = "支付类型列表")
    private List<PosPayTypeSettlementModel> posPayTypeSettlementModelList;

    @ApiModelProperty(value = "日结日期", example = "2021-09-14")
    private String settleDate;

}
