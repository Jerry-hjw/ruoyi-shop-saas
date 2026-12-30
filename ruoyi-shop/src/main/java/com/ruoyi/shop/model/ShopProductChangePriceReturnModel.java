package com.ruoyi.shop.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ShopProductChangePriceReturnModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<ShopProductChangePriceFinalModel> productModelFinalList;

    private List<ShopChangeProductPriceImportModel> compositeProductList;

}




























