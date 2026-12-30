package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetBrandCategoryListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "一级分类的集合")
    private List<GetBrandCategoryListModel> getBrandCategoryList;
}
