package com.ruoyi.shop.model;

import java.math.BigDecimal;

public class CombinProductModel {

    private Long id;

    private Long skuId;

    private String name;

    private String count;

    private BigDecimal price;

    private BigDecimal oldPrice;

    private String pic;

    private String oldPic;

    private Integer warehouseType;

    private String spData;

    private BigDecimal enPrimeurPrice;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(BigDecimal oldPrice) {
        this.oldPrice = oldPrice;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public String getOldPic() {
        return oldPic;
    }

    public void setOldPic(String oldPic) {
        this.oldPic = oldPic;
    }

    public Integer getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer warehouseType) {
        this.warehouseType = warehouseType;
    }

    public String getSpData() {
        return spData;
    }

    public void setSpData(String spData) {
        this.spData = spData;
    }

    public BigDecimal getEnPrimeurPrice() {
        return enPrimeurPrice;
    }

    public void setEnPrimeurPrice(BigDecimal enPrimeurPrice) {
        this.enPrimeurPrice = enPrimeurPrice;
    }
}
