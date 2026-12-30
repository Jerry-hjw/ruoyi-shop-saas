package com.ruoyi.shop.model.api.response.body.takeDelivery;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class GetPickUpRecordListResponseBody extends ResponseBody {
    @ApiModelProperty(value = "提货记录列表")
    private List<PickUpRecordModel> pickUpRecordModelList;

    @ApiModelProperty(value = "总条数")
    private Integer totalCount;

    public List<PickUpRecordModel> getPickUpRecordModelList() {
        return pickUpRecordModelList;
    }

    public void setPickUpRecordModelList(List<PickUpRecordModel> pickUpRecordModelList) {
        this.pickUpRecordModelList = pickUpRecordModelList;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }
}
