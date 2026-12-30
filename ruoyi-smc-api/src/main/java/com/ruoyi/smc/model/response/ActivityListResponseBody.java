package com.ruoyi.smc.model.response;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcActivityModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
@Data
public class ActivityListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "活动列表")
    List<SmcActivityModel> activityList;

    @ApiModelProperty(value = "列表总数")
    Long total;

}
