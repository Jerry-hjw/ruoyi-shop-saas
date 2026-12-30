package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcOrderListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * GetOrderListResponseBody
 */
@Data
public class GetOrderListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "订单列表信息")
    private List<SmcOrderListModel> orderList;

    @ApiModelProperty(value = "总条数")
    private Long totalCount;

    @ApiModelProperty(value = "总佣金")
    private BigDecimal totalCommission;
}
