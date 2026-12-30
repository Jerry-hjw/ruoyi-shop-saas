package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.smc.model.SmcBrandListModel;
import com.ruoyi.smc.model.SmcCategoryListModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CategoryAndBrandListResponseBody extends ResponseBody {
    @ApiModelProperty(value = "品牌列表")
    List<SmcBrandListModel> brandList;

    @ApiModelProperty(value = "分类列表")
    List<SmcCategoryListModel> categoryList;
}
