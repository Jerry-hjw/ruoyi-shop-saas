package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.shop.model.common.DynamicSearchModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetWarehouseProductRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页数量", example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "仓库类型", example = "0")
    private Integer[] warehouseType;

    @ApiModelProperty(value = "品牌ID", example = "0")
    private Long[] brandId;

    @ApiModelProperty(value = "是否按销量排序", example = "true")
    private Boolean isSortBySalesDesc;

    private String minPrice;

    private String maxPrice;

    /**
     * null 不按銷量排序
     * true     asc
     * false    desc
     */
    @ApiModelProperty(value = "是否按销量小到大排序", required = true, example = "true")
    private Boolean isSortByPriceAsc;

    @ApiModelProperty(value = "新品")
    private Boolean isSortByCreateTimeDesc;

    @ApiModelProperty(value = "分类ID", example = "0")
    private Long[] categoryId;

    @ApiModelProperty(value = "查询值", example = "啤酒")
    private String searchValue;

    @ApiModelProperty(value = "是否为点击查询", example = "true")
    private Boolean isClickSearch;

    @ApiModelProperty(value = "是否按综合排序", example = "true")
    private Boolean sortByComprehensive;

    @ApiModelProperty(value = "动态查询对象1")
    private DynamicSearchModel dynamicSearchModelOne;

    @ApiModelProperty(value = "动态查询对象2")
    private DynamicSearchModel dynamicSearchModelTwo;

    @ApiModelProperty(value = "动态查询对象3")
    private DynamicSearchModel dynamicSearchModelThree;

    @ApiModelProperty(value = "是否只显示有货商品")
    private Boolean onlyShowAvailable;

    public Boolean getOnlyShowAvailable() {
        return onlyShowAvailable;
    }

    public void setOnlyShowAvailable(Boolean onlyShowAvailable) {
        this.onlyShowAvailable = onlyShowAvailable;
    }

    public Boolean getSortByCreateTimeDesc() {
        return isSortByCreateTimeDesc;
    }

    public void setSortByCreateTimeDesc(Boolean sortByCreateTimeDesc) {
        isSortByCreateTimeDesc = sortByCreateTimeDesc;
    }

    public DynamicSearchModel getDynamicSearchModelOne() {
        return dynamicSearchModelOne;
    }

    public void setDynamicSearchModelOne(DynamicSearchModel dynamicSearchModelOne) {
        this.dynamicSearchModelOne = dynamicSearchModelOne;
    }

    public DynamicSearchModel getDynamicSearchModelTwo() {
        return dynamicSearchModelTwo;
    }

    public void setDynamicSearchModelTwo(DynamicSearchModel dynamicSearchModelTwo) {
        this.dynamicSearchModelTwo = dynamicSearchModelTwo;
    }

    public DynamicSearchModel getDynamicSearchModelThree() {
        return dynamicSearchModelThree;
    }

    public void setDynamicSearchModelThree(DynamicSearchModel dynamicSearchModelThree) {
        this.dynamicSearchModelThree = dynamicSearchModelThree;
    }

    public Boolean getSortByComprehensive() {
        return sortByComprehensive;
    }

    public void setSortByComprehensive(Boolean sortByComprehensive) {
        this.sortByComprehensive = sortByComprehensive;
    }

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

    public Boolean getSortBySalesDesc() {
        return isSortBySalesDesc;
    }

    public void setSortBySalesDesc(Boolean sortBySalesDesc) {
        isSortBySalesDesc = sortBySalesDesc;
    }

    public Boolean getSortByPriceAsc() {
        return isSortByPriceAsc;
    }

    public void setSortByPriceAsc(Boolean sortByPriceAsc) {
        isSortByPriceAsc = sortByPriceAsc;
    }

    public String getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(String minPrice) {
        this.minPrice = minPrice;
    }

    public String getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(String maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Long[] getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long[] categoryId) {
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
