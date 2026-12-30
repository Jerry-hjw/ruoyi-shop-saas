package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetRecommendListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "人气推荐产品列表")
    List<GetRecommendListModel> getRecommendList;

    @ApiModelProperty(value = "总记录数")
    Long total;
}
