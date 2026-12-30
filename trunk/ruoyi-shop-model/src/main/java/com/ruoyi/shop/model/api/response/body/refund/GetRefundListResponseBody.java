package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class GetRefundListResponseBody extends ResponseBody {
    @ApiModelProperty(value = "退货单列表")
    private List<GetRefundListModel> getRefundListModels;

    public List<GetRefundListModel> getGetRefundListModels() {
        return getRefundListModels;
    }

    public void setGetRefundListModels(List<GetRefundListModel> getRefundListModels) {
        this.getRefundListModels = getRefundListModels;
    }
}
