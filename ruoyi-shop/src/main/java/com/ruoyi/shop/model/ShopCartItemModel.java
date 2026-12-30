package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopCartItem;
import lombok.Data;

@Data
public class ShopCartItemModel extends ShopCartItem {

    private Integer productStatus;

    private Integer productDeleteStatus;

    private Integer productWarehouseStatus;

    private Long stockQuantity;
    private Integer isCollection;

    public Integer getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(Integer productStatus) {
        this.productStatus = productStatus;
    }

    public Integer getProductDeleteStatus() {
        return productDeleteStatus;
    }

    public void setProductDeleteStatus(Integer productDeleteStatus) {
        this.productDeleteStatus = productDeleteStatus;
    }

    public Integer getProductWarehouseStatus() {
        return productWarehouseStatus;
    }

    public void setProductWarehouseStatus(Integer productWarehouseStatus) {
        this.productWarehouseStatus = productWarehouseStatus;
    }

    public Integer getIsCollection() {
        return isCollection;
    }

    public void setIsCollection(Integer isCollection) {
        this.isCollection = isCollection;
    }
}
