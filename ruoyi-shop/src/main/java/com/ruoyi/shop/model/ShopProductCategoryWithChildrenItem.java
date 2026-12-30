package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopProductCategory;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Created by macro on 2018/5/25.
 */
public class ShopProductCategoryWithChildrenItem extends ShopProductCategory {
    @Getter
    @Setter
    private List<ShopProductCategory> children;

}
