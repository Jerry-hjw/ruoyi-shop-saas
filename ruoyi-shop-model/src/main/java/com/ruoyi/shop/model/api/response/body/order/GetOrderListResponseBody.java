package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * PrivacyPolicyResponseBody
 *
 * @author haojun.wu
 */
public class GetOrderListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "订单列表信息")
    private List<GetOrderListModel> getOrderListModels;

    @ApiModelProperty(value = "总条数")
    private Integer totalCount;

    public List<GetOrderListModel> getGetOrderListModels() {
        return getOrderListModels;
    }

    public void setGetOrderListModels(List<GetOrderListModel> getOrderListModels) {
        this.getOrderListModels = getOrderListModels;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }
}
