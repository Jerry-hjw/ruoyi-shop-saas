package com.ruoyi.shop.model.api.request.body.takeDelivery;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetPickUpRecordListRequestBody extends RequestBody {
    @ApiModelProperty(value = "每页记录条数", example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "提货时间", example = "2021-05-26")
    private String starTime;

    @ApiModelProperty(value = "提货时间", example = "2021-05-27")
    private String endTime;

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public String getStarTime() {
        return starTime;
    }

    public void setStarTime(String starTime) {
        this.starTime = starTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
}
