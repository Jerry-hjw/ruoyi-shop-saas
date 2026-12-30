package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class GetCollectionTotalResponseBody extends ResponseBody {

    @ApiModelProperty(value = "总收藏数", example = "1")
    Integer allCollectTotal;

}
