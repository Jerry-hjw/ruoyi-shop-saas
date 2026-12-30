package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

/**
 * GetContentRequestBody
 *
 * @author haojun.wu
 */
public class GetOrderListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页记录条数", required = true, example = "8")
    private String pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private String currentPage;

    @ApiModelProperty(value = "状态", required = true, example = "1")
    private Integer status;

    private String searchValue;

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

    public String getSearchValue() {
        return searchValue;
    }

    public void setSearchValue(String searchValue) {
        this.searchValue = searchValue;
    }
}
