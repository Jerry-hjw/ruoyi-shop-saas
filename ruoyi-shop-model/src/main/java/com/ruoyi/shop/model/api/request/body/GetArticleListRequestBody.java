package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetArticleListRequestBody extends RequestBody {

    @ApiModelProperty(value = "文章分类ID")
    private Long articleCategoryId;

    @ApiModelProperty(value = "当前页")
    private Integer currentPage;

    @ApiModelProperty(value = "一页显示条数")
    private Integer pageSize;

}
