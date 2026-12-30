package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetNewProductListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页数量", example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "仓库类型", example = "0")
    private Integer[] warehouseType;

    @ApiModelProperty(value = "品牌ID", example = "0")
    private Long[] brandId;

    @ApiModelProperty(value = "是否按销量排序", example = "true")
    private Boolean isSortBySales;

    /**
     * null 不按銷量排序
     * true     asc
     * false    desc
     */
    @ApiModelProperty(value = "是否按销量小到大排序", required = true, example = "true")
    private Boolean isSortByPriceAsc;

    @ApiModelProperty(value = "分类ID", example = "0")
    private Long categoryId;

    @ApiModelProperty(value = "查询值", example = "啤酒")
    private String searchValue;

    @ApiModelProperty(value = "是否为点击查询", example = "true")
    private Boolean isClickSearch;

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

    public Integer[] getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer[] warehouseType) {
        this.warehouseType = warehouseType;
    }

    public Long[] getBrandId() {
        return brandId;
    }

    public void setBrandId(Long[] brandId) {
        this.brandId = brandId;
    }

    public Boolean getSortBySales() {
        return isSortBySales;
    }

    public void setSortBySales(Boolean sortBySales) {
        isSortBySales = sortBySales;
    }

    public Boolean getSortByPriceAsc() {
        return isSortByPriceAsc;
    }

    public void setSortByPriceAsc(Boolean sortByPriceAsc) {
        isSortByPriceAsc = sortByPriceAsc;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getSearchValue() {
        return searchValue;
    }

    public void setSearchValue(String searchValue) {
        this.searchValue = searchValue;
    }

    public Boolean getClickSearch() {
        return isClickSearch;
    }

    public void setClickSearch(Boolean clickSearch) {
        isClickSearch = clickSearch;
    }
}
