package com.ruoyi.shop.form;

import com.ruoyi.shop.domain.ShopProduct;
import lombok.Data;

import java.io.Serializable;

/**
 * shop_product form
 */
@Data
public class ShopProductForm extends ShopProduct implements Serializable {

    private Integer pageSize;

    private Integer currentPage;

}
