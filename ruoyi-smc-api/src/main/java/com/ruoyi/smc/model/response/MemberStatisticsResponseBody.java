package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcMemberStatisticsModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class MemberStatisticsResponseBody extends ResponseBody {

    @ApiModelProperty(value = "会员列表信息")
    private List<SmcMemberStatisticsModel> memberList;

    @ApiModelProperty(value = "总条数")
    private Long totalCount;
}
