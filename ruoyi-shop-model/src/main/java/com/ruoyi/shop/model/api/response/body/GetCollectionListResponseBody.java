package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class GetCollectionListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "查詢收藏列表", example = "1")
    List<CollectionModel> collectionModelList;

    @ApiModelProperty(value = "查詢收藏列表总数", example = "1")
    Long total;

}
