package com.ruoyi.shop.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品警戒庫存 Model
 * Created by macro on 2018/4/26.
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ShopProductStockWarnModel {

    private String productId;

    private String productSn;

    private String productName;

    private String productPic;

    private String productStock;

    private String productLowStock;

    private String productSale;

    private String skuId;

    private String skuStock;

    private String skuLowStock;

    private String skuSale;

    private String spec;

    private String skuSpData;

    private String skuCode;

    private String skuPic;

    private Integer warehouseType;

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

    public String getProductPic() {
        return productPic;
    }

    public void setProductPic(String productPic) {
        this.productPic = productPic;
    }

    public String getProductStock() {
        return productStock;
    }

    public void setProductStock(String productStock) {
        this.productStock = productStock;
    }

    public String getProductLowStock() {
        return productLowStock;
    }

    public void setProductLowStock(String productLowStock) {
        this.productLowStock = productLowStock;
    }

    public String getProductSale() {
        return productSale;
    }

    public void setProductSale(String productSale) {
        this.productSale = productSale;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public String getSkuStock() {
        return skuStock;
    }

    public void setSkuStock(String skuStock) {
        this.skuStock = skuStock;
    }

    public String getSkuLowStock() {
        return skuLowStock;
    }

    public void setSkuLowStock(String skuLowStock) {
        this.skuLowStock = skuLowStock;
    }

    public String getSkuSale() {
        return skuSale;
    }

    public void setSkuSale(String skuSale) {
        this.skuSale = skuSale;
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
}
