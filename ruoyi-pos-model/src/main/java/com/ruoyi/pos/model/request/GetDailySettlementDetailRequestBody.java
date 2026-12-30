package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetWarehouseRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetDailySettlementDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "日结日期", example = "2021-09-14")
    private String settleDate;

    @ApiModelProperty(value = "日结类型(已弃用)", example = "0:pos机线下订单日结;1:线上订单现金支付日结")
    private Integer settleType = 0;

}
