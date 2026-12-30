package com.ruoyi.shop.form;

import com.ruoyi.shop.domain.ShopDistributor;

public class H5ProductQueryForm extends ShopDistributor {

    private Integer[] warehouseTypeArray;

    private Long[] brandIdArray;

    private Integer pageSize;

    private Integer currentPage;

    private Boolean isSortBySalesDesc;

    private Boolean isSortByPriceAsc;

    private Boolean isSortByCreateTimeDesc;

    private Long[] categoryIdArray;

    private String searchValue;

    private Boolean isSortByComprehensive;

    private String minPrice;

    private String maxPrice;

    // 动态查询条件①
    private Boolean isNeedSearchOne;
    private String[] dynamicSearchValueArrayOne;
    Long productAttributeIdOne;

    // 动态查询条件②
    private Boolean isNeedSearchTwo;
    private String[] dynamicSearchValueArrayTwo;
    Long productAttributeIdTwo;

    // 动态查询条件③
    private Boolean isNeedSearchThree;
    private String[] dynamicSearchValueArrayThree;
    Long productAttributeIdThree;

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

    public Boolean getNeedSearchOne() {
        return isNeedSearchOne;
    }

    public void setNeedSearchOne(Boolean needSearchOne) {
        isNeedSearchOne = needSearchOne;
    }

    public String[] getDynamicSearchValueArrayOne() {
        return dynamicSearchValueArrayOne;
    }

    public void setDynamicSearchValueArrayOne(String[] dynamicSearchValueArrayOne) {
        this.dynamicSearchValueArrayOne = dynamicSearchValueArrayOne;
    }

    public Long getProductAttributeIdOne() {
        return productAttributeIdOne;
    }

    public void setProductAttributeIdOne(Long productAttributeIdOne) {
        this.productAttributeIdOne = productAttributeIdOne;
    }

    public Boolean getNeedSearchTwo() {
        return isNeedSearchTwo;
    }

    public void setNeedSearchTwo(Boolean needSearchTwo) {
        isNeedSearchTwo = needSearchTwo;
    }

    public String[] getDynamicSearchValueArrayTwo() {
        return dynamicSearchValueArrayTwo;
    }

    public void setDynamicSearchValueArrayTwo(String[] dynamicSearchValueArrayTwo) {
        this.dynamicSearchValueArrayTwo = dynamicSearchValueArrayTwo;
    }

    public Long getProductAttributeIdTwo() {
        return productAttributeIdTwo;
    }

    public void setProductAttributeIdTwo(Long productAttributeIdTwo) {
        this.productAttributeIdTwo = productAttributeIdTwo;
    }

    public Boolean getNeedSearchThree() {
        return isNeedSearchThree;
    }

    public void setNeedSearchThree(Boolean needSearchThree) {
        isNeedSearchThree = needSearchThree;
    }

    public String[] getDynamicSearchValueArrayThree() {
        return dynamicSearchValueArrayThree;
    }

    public void setDynamicSearchValueArrayThree(String[] dynamicSearchValueArrayThree) {
        this.dynamicSearchValueArrayThree = dynamicSearchValueArrayThree;
    }

    public Long getProductAttributeIdThree() {
        return productAttributeIdThree;
    }

    public void setProductAttributeIdThree(Long productAttributeIdThree) {
        this.productAttributeIdThree = productAttributeIdThree;
    }

    public Boolean getSortByComprehensive() {
        return isSortByComprehensive;
    }

    public void setSortByComprehensive(Boolean sortByComprehensive) {
        isSortByComprehensive = sortByComprehensive;
    }

    public Long[] getBrandIdArray() {
        return brandIdArray;
    }

    public void setBrandIdArray(Long[] brandIdArray) {
        this.brandIdArray = brandIdArray;
    }

    public String getSearchValue() {
        return searchValue;
    }

    public void setSearchValue(String searchValue) {
        this.searchValue = searchValue;
    }

    public Long[] getCategoryIdArray() {
        return categoryIdArray;
    }

    public void setCategoryIdArray(Long[] categoryIdArray) {
        this.categoryIdArray = categoryIdArray;
    }

    public Integer[] getWarehouseTypeArray() {
        return warehouseTypeArray;
    }

    public void setWarehouseTypeArray(Integer[] warehouseTypeArray) {
        this.warehouseTypeArray = warehouseTypeArray;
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
}
