package com.ruoyi.shop.model;

import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品警戒庫存 Model
 * Created by macro on 2018/4/26.
 */
@EqualsAndHashCode(callSuper = false)
public class ShopProductInventoryWarnModel {

    private String productId;

    private String productSn;

    private String productName;

    private String productPic;

    // ---------------------------------------------------------------------------------

    private BigDecimal stock;

    private BigDecimal lockStock;

    private BigDecimal lowStock;

    // ---------------------------------------------------------------------------------

    private String sale;

    private String skuId;

    private BigDecimal skuLowStock;

    private String spec;

    private String skuSpData;

    private String skuCode;

    private String skuPic;

    private Integer warehouseType;

    private Integer type;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductSn() {
        return productSn;
    }

    public void setProductSn(String productSn) {
        this.productSn = productSn;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getStock() {
        return stock;
    }

    public void setStock(BigDecimal stock) {
        this.stock = stock;
    }

    public BigDecimal getLockStock() {
        return lockStock;
    }

    public void setLockStock(BigDecimal lockStock) {
        this.lockStock = lockStock;
    }

    public BigDecimal getLowStock() {
        return lowStock;
    }

    public void setLowStock(BigDecimal lowStock) {
        this.lowStock = lowStock;
    }

    public String getSale() {
        return sale;
    }

    public void setSale(String sale) {
        this.sale = sale;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public BigDecimal getSkuLowStock() {
        return skuLowStock;
    }

    public void setSkuLowStock(BigDecimal skuLowStock) {
        this.skuLowStock = skuLowStock;
    }

    public String getSpec() {
        return spec;
    }

    public void setSpec(String spec) {
        this.spec = spec;
    }

    public String getSkuSpData() {
        return skuSpData;
    }

    public void setSkuSpData(String skuSpData) {
        this.skuSpData = skuSpData;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getSkuPic() {
        return skuPic;
    }

    public void setSkuPic(String skuPic) {
        this.skuPic = skuPic;
    }

    public Integer getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer warehouseType) {
        this.warehouseType = warehouseType;
    }

    public String getProductPic() {
        return productPic;
    }

    public void setProductPic(String productPic) {
        this.productPic = productPic;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
