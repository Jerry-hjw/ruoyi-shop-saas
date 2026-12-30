package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ApplyJoinResponseBody extends ResponseBody {

    @ApiModelProperty(value = "分销商状态", example = "0 - 待审批，1- 审批通过, 2 - 审批不通过")
    private Integer auditStatus;

}
