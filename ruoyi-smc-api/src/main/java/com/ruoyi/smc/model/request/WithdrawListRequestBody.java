package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class WithdrawListRequestBody extends RequestBody {

    @ApiModelProperty(value = "状态", example = "（0待审核 1待转账 2已转账 3已拒绝）")
    private Integer status;

    @ApiModelProperty(value = "开始时间", required = true, example = "2022-01-01")
    private String startTime;

    @ApiModelProperty(value = "结束时间", required = true, example = "2022-01-02")
    private String endTime;

    @ApiModelProperty(value = "每页记录条数", required = true, example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private Integer currentPage;

}
