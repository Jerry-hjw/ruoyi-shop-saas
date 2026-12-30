package com.ruoyi.shop.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class ShopWarehouseProductModel implements Serializable {

    private Long id;

    private String name;

    private String pic;

    private BigDecimal showDefaultPrice;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public BigDecimal getShowDefaultPrice() {
        return showDefaultPrice;
    }

    public void setShowDefaultPrice(BigDecimal showDefaultPrice) {
        this.showDefaultPrice = showDefaultPrice;
    }
}