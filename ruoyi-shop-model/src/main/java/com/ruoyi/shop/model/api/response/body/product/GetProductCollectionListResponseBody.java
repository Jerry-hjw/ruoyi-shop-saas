package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * PrivacyPolicyResponseBody
 *
 * @author haojun.wu
 */
public class GetProductCollectionListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "商品收藏列表")
    private List<GetProductCollectionListModel> getMemberCartItemModels;

    @ApiModelProperty(value = "商品收藏列表总条数")
    private Integer total;

    public List<GetProductCollectionListModel> getGetMemberCartItemModels() {
        return getMemberCartItemModels;
    }

    public void setGetMemberCartItemModels(List<GetProductCollectionListModel> getMemberCartItemModels) {
        this.getMemberCartItemModels = getMemberCartItemModels;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }
}
