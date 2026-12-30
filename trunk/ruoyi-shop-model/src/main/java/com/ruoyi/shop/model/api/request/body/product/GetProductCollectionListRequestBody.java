package com.ruoyi.shop.model.api.request.body.product;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

/**
 * GetContentRequestBody
 *
 * @author haojun.wu
 */
public class GetProductCollectionListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页记录条数", required = true, example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "类型", required = true, example = "1")
    private Integer type;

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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
