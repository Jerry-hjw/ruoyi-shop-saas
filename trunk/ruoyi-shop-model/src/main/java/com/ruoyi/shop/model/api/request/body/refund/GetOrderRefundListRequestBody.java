package com.ruoyi.shop.model.api.request.body.refund;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetOrderRefundListRequestBody extends RequestBody {

    @ApiModelProperty(value = "-1全部、0待审批、1待入库、2待退款、3已完成")
    private Integer showRefundStatus;

    @ApiModelProperty(value = "当前页")
    private Integer currentPage;

    @ApiModelProperty(value = "一页内容是数")
    private Integer pageSize;

    public Integer getShowRefundStatus() {
        return showRefundStatus;
    }

    public void setShowRefundStatus(Integer showRefundStatus) {
        this.showRefundStatus = showRefundStatus;
    }

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
