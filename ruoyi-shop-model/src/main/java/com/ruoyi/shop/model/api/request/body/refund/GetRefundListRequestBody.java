package com.ruoyi.shop.model.api.request.body.refund;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetRefundListRequestBody extends RequestBody {
    @ApiModelProperty(value = "每页记录条数", required = true, example = "10")
    private String pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private String currentPage;

    @ApiModelProperty(value = "状态", required = true, example = "1")
    private Integer status;

    public String getPageSize() {
        return pageSize;
    }

    public void setPageSize(String pageSize) {
        this.pageSize = pageSize;
    }

    public String getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(String currentPage) {
        this.currentPage = currentPage;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
