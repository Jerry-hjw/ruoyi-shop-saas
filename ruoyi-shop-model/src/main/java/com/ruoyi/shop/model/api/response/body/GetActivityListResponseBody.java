package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetActivityListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "精选活动列表")
    List<ActivityModel> getActivityList;

    @ApiModelProperty(value = "总条数")
    private Integer totalCount;
}
