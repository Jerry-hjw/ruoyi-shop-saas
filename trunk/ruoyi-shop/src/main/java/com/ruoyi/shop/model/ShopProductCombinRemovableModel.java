package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopProductCombinRemovable;
import lombok.Data;

import java.io.Serializable;

/**
 * 组合商品对象 shop_product_combin_removable
 *
 * @author ruoyi
 * @date 2021-12-07
 */
@Data
public class ShopProductCombinRemovableModel extends ShopProductCombinRemovable implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主商品名
     */
    private String productMainName;

    /**
     * 组合商品名
     */
    private String productCombinName;

    private Integer isRemovable;



}
