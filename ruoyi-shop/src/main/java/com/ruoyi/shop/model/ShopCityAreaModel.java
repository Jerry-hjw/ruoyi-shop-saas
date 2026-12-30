package com.ruoyi.shop.model;

import lombok.Data;

import java.util.List;

@Data
public class ShopCityAreaModel extends ShopCountyAreaModel  {

    private List<ShopCountyAreaModel> children;
}
