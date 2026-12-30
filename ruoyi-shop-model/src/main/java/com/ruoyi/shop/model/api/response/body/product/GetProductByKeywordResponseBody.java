package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetProductByKeywordResponseBody extends ResponseBody {

    @ApiModelProperty(value = "商品列表")
    private List<GetProductSearchModel> productModelList;

    @ApiModelProperty(value = "总商品数")
    private Long total;

}
