package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * GetDynamicQueryObjectResponseBody
 *
 * @author haojun.wu
 */
public class GetDynamicQueryObjectResponseBody extends ResponseBody {

    @ApiModelProperty(value = "商品列表")
    private List<GetDynamicQueryObjectModel> dynamicQueryObjectModelList;

    public List<GetDynamicQueryObjectModel> getDynamicQueryObjectModelList() {
        return dynamicQueryObjectModelList;
    }

    public void setDynamicQueryObjectModelList(List<GetDynamicQueryObjectModel> dynamicQueryObjectModelList) {
        this.dynamicQueryObjectModelList = dynamicQueryObjectModelList;
    }

}
