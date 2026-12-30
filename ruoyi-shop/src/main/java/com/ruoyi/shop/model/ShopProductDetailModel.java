package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品视图Model
 *
 * @author haojun.wu
 */
@Data
public class ShopProductDetailModel {

    private Long id;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer warehouseType;

    private Integer lowStock;

    private Integer status;

    private Long productId;

    private String productName;

    private String productPic;

    private Integer sale;

    private BigDecimal agentPrice;

    private BigDecimal secAgentPrice;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPrice;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPrice;

    private Integer stock;

    private Integer saleStock;

    private Integer isCollection;

    private Integer isRemovable;

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public BigDecimal getAgentPrice() {
        return agentPrice;
    }

    public void setAgentPrice(BigDecimal agentPrice) {
        this.agentPrice = agentPrice;
    }

    public BigDecimal getSecAgentPrice() {
        return secAgentPrice;
    }

    public void setSecAgentPrice(BigDecimal secAgentPrice) {
        this.secAgentPrice = secAgentPrice;
    }

    public Integer getSale() {
        return sale;
    }

    public void setSale(Integer sale) {
        this.sale = sale;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public Integer getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer warehouseType) {
        this.warehouseType = warehouseType;
    }

    public Integer getLowStock() {
        return lowStock;
    }

    public void setLowStock(Integer lowStock) {
        this.lowStock = lowStock;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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

    public Integer getIsCollection() {
        return isCollection;
    }

    public void setIsCollection(Integer isCollection) {
        this.isCollection = isCollection;
    }
}
