package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author haojun.wu
 */
@Data
public class GetOrderRefundListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "退款列表")
    private List<OrderRefundModel> orderRefundModelList;

    @ApiModelProperty(value = "总数")
    private Long total;

}
