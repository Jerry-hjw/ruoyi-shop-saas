package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * GetProductListResponseBody
 *
 * @author haojun.wu
 */
public class GetProductListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "商品列表")
    private List<GetProductModel> productModelList;

    @ApiModelProperty(value = "总商品数")
    private Long total;

    public List<GetProductModel> getProductModelList() {
        return productModelList;
    }

    public void setProductModelList(List<GetProductModel> productModelList) {
        this.productModelList = productModelList;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }
}
