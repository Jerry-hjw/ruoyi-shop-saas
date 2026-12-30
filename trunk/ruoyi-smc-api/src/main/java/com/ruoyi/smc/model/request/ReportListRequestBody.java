package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ReportListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页记录条数", required = true, example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "开始月份", example = "202201")
    private Integer startTime;

    @ApiModelProperty(value = "结束月份", example = "202201")
    private Integer endTime;

}
