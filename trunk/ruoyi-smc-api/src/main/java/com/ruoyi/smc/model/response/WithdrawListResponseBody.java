package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcWithdrawListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class WithdrawListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "销售员列表")
    List<SmcWithdrawListModel> withdrawList;

    @ApiModelProperty(value = "列表总数")
    Long totalCount;

}
