package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetArticleListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "查詢收藏列表")
    List<ArticleModel> articleModelList;

    @ApiModelProperty(value = "查詢收藏列表总数")
    Long total;

}
