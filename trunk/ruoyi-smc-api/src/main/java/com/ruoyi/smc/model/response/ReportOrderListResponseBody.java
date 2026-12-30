package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcReportDetailModel;
import com.ruoyi.smc.model.SmcReportOrderModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ReportOrderListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "报表详情(第一页返回)")
    SmcReportDetailModel report;

    @ApiModelProperty(value = "订单列表")
    List<SmcReportOrderModel> orderList;

    @ApiModelProperty(value = "列表总数")
    Long total;

}
