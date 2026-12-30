package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetNewProductListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "新品列表")
    List<GetNewProductListModel> getNewProductList;

    @ApiModelProperty(value = "新品列表总数")
    Long total;

}
