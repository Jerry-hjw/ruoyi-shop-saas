package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class GetTakeRecordListResponseBody extends ResponseBody {
    @ApiModelProperty(value = "提货单记录")
    private List<TakeRecordModel> takeRecordModels;

    @ApiModelProperty(value = "是否已全部提取")
    private boolean isTakeAll;

    @ApiModelProperty(value = "是否已退款")
    private boolean isRefund;

    public List<TakeRecordModel> getTakeRecordModels() {
        return takeRecordModels;
    }

    public void setTakeRecordModels(List<TakeRecordModel> takeRecordModels) {
        this.takeRecordModels = takeRecordModels;
    }

    public boolean isTakeAll() {
        return isTakeAll;
    }

    public void setTakeAll(boolean takeAll) {
        isTakeAll = takeAll;
    }

    public boolean isRefund() {
        return isRefund;
    }

    public void setRefund(boolean refund) {
        isRefund = refund;
    }
}
