package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;

public class CollectionModel extends ResponseBody {

    @ApiModelProperty(value = "收藏ID", example = "1")
    private Long id;

    @ApiModelProperty(value = "收藏时间", example = "1")
    private Date createTime;

    @ApiModelProperty(value = "商品ID", example = "1")
    private Long productId;

    @ApiModelProperty(value = "商品名称", example = "卡乐比")
    private String productName;

    @ApiModelProperty(value = "商品图片", example = "/")
    private String productPic;

    @ApiModelProperty(value = "商品价格", example = "200")
    private BigDecimal productPrice;

    @ApiModelProperty(value = "类型", example = "0普通商品、1精选活动商品、2秒杀活动商品")
    private Integer type;

    @ApiModelProperty(value = "仓库类型", example = "0保税仓、1国内仓、2海外仓")
    private Integer warehouseType;

    @ApiModelProperty(value = "是否有效", example = "true")
    private Boolean isEffective;

    @ApiModelProperty(value = "精选活动商品ID")
    private Long activityProductId;

    @ApiModelProperty(value = "秒杀活动商品ID")
    private Long seckillProductId;

    @ApiModelProperty(value = "库存数")
    private Integer stockQuantity;

    @ApiModelProperty(value = "是否是收藏品")
    private Integer isCollection;

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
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

    public String getProductPic() {
        return productPic;
    }

    public void setProductPic(String productPic) {
        this.productPic = productPic;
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

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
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

    public Boolean getEffective() {
        return isEffective;
    }

    public void setEffective(Boolean effective) {
        isEffective = effective;
    }

    public Integer getIsCollection() {
        return isCollection;
    }

    public void setIsCollection(Integer isCollection) {
        this.isCollection = isCollection;
    }
}
