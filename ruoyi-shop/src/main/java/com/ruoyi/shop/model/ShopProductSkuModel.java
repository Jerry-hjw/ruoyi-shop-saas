package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopSkuStock;

import java.util.List;

public class ShopProductSkuModel extends ShopProduct {

    private List<ShopSkuStock> shopSkuStockList;

    public List<ShopSkuStock> getShopSkuStockList() {
        return shopSkuStockList;
    }

    public void setShopSkuStockList(List<ShopSkuStock> shopSkuStockList) {
        this.shopSkuStockList = shopSkuStockList;
    }
}
