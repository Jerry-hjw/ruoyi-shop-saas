package com.ruoyi.shop.model.api.request.body.product;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

/**
 * GetContentRequestBody
 *
 * @author haojun.wu
 */
public class GetProductListRequestBody extends RequestBody {

    @ApiModelProperty(value = "活动ID", required = true, example = "8")
    private String id;

    @ApiModelProperty(value = "每页记录条数", required = true, example = "8")
    private String pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private String currentPage;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

}
