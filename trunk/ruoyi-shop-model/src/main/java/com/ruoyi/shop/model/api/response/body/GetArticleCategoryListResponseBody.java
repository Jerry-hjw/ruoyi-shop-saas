package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetArticleCategoryListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "文章分类列表")
    List<ArticleCategoryModel> articleCategoryModelList;

}
