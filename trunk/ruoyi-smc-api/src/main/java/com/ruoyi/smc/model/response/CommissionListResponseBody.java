package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcCommissionListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CommissionListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "流水列表信息")
    private List<SmcCommissionListModel> commissionList;

    @ApiModelProperty(value = "总条数")
    private Long totalCount;
}
