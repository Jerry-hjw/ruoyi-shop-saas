package com.ruoyi.shop.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * ShopMemberCollectionModel
 *
 * @author ruoyi
 * @date 2021-03-17
 */
@Data
public class ShopMemberCollectionModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Date createTime;

    private Long productId;

    private String productName;

    private String productPic;

    private BigDecimal productPrice;

    private BigDecimal productAgentPrice;

    private BigDecimal productSecAgentPrice;

    private BigDecimal productRegionalAgentPrice;

    private BigDecimal productProvincialAgentPrice;

    private Long memberId;

    private Integer type;

    private Integer warehouseType;

    private Integer productDeleteStatus;

    private Integer productPublishStatus;

    private Integer warehousePublishStatus;

    private Long activityProductId;

    private BigDecimal activityProductPrice;

    private String activityStatus;

    private Long seckillProductId;

    private BigDecimal seckillProductPrice;

    private String seckillTimeStatus;

    private String seckillStatus;

    private Integer stockQuantity;

    private Integer isCollection;

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public BigDecimal getProductAgentPrice() {
        return productAgentPrice;
    }

    public void setProductAgentPrice(BigDecimal productAgentPrice) {
        this.productAgentPrice = productAgentPrice;
    }

    public BigDecimal getProductSecAgentPrice() {
        return productSecAgentPrice;
    }

    public void setProductSecAgentPrice(BigDecimal productSecAgentPrice) {
        this.productSecAgentPrice = productSecAgentPrice;
    }

    public BigDecimal getActivityProductPrice() {
        return activityProductPrice;
    }

    public void setActivityProductPrice(BigDecimal activityProductPrice) {
        this.activityProductPrice = activityProductPrice;
    }

    public BigDecimal getSeckillProductPrice() {
        return seckillProductPrice;
    }

    public void setSeckillProductPrice(BigDecimal seckillProductPrice) {
        this.seckillProductPrice = seckillProductPrice;
    }

    public String getSeckillTimeStatus() {
        return seckillTimeStatus;
    }

    public void setSeckillTimeStatus(String seckillTimeStatus) {
        this.seckillTimeStatus = seckillTimeStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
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

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer warehouseType) {
        this.warehouseType = warehouseType;
    }

    public Integer getProductDeleteStatus() {
        return productDeleteStatus;
    }

    public void setProductDeleteStatus(Integer productDeleteStatus) {
        this.productDeleteStatus = productDeleteStatus;
    }

    public Integer getProductPublishStatus() {
        return productPublishStatus;
    }

    public void setProductPublishStatus(Integer productPublishStatus) {
        this.productPublishStatus = productPublishStatus;
    }

    public Integer getWarehousePublishStatus() {
        return warehousePublishStatus;
    }

    public void setWarehousePublishStatus(Integer warehousePublishStatus) {
        this.warehousePublishStatus = warehousePublishStatus;
    }

    public String getActivityStatus() {
        return activityStatus;
    }

    public void setActivityStatus(String activityStatus) {
        this.activityStatus = activityStatus;
    }


    public String getSeckillStatus() {
        return seckillStatus;
    }

    public void setSeckillStatus(String seckillStatus) {
        this.seckillStatus = seckillStatus;
    }

    public Long getActivityProductId() {
        return activityProductId;
    }

    public void setActivityProductId(Long activityProductId) {
        this.activityProductId = activityProductId;
    }

    public Long getSeckillProductId() {
        return seckillProductId;
    }

    public void setSeckillProductId(Long seckillProductId) {
        this.seckillProductId = seckillProductId;
    }

    public Integer getIsCollection() {
        return isCollection;
    }

    public void setIsCollection(Integer isCollection) {
        this.isCollection = isCollection;
    }
}
