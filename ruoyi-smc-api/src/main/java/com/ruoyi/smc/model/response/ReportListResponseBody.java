package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcReportListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ReportListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "报表列表")
    List<SmcReportListModel> reportList;

    @ApiModelProperty(value = "列表总数")
    Long total;

}
