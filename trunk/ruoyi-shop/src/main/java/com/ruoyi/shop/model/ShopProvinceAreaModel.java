package com.ruoyi.shop.model;

import lombok.Data;

import java.util.List;


@Data
public class ShopProvinceAreaModel extends ShopCountyAreaModel {

    private List<ShopProvinceAreaModel> children;
}
