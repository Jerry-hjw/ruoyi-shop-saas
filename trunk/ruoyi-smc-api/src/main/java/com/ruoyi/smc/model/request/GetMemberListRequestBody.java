package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetMemberListRequestBody extends RequestBody {

    @ApiModelProperty(value = "身份", required = true, example = "身份（0-全部 1-普通会员 2-分销商 3-加盟商）")
    private Integer type;

    @ApiModelProperty(value = "开始时间", required = true, example = "2021-01-01")
    private String startTime;

    @ApiModelProperty(value = "结束时间", required = true, example = "2023-01-01")
    private String endTime;

    @ApiModelProperty(value = "每页记录条数", required = true, example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "会员名称/手机号码", example = "0001")
    private String searchValue;
}
