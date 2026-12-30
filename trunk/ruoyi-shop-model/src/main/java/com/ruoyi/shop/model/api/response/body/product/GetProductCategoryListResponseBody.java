package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetProductCategoryListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "商品分类List")
    private List<GetProductCategoryModel> getProductCategoryModelList;

}
