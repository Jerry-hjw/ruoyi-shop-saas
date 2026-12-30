package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品属性参数对象 shop_product_attribute
 *
 * @author ruoyi
 * @date 2020-12-21
 */
@Data
public class ShopProductAttributeAndValueModel extends ShopProductAttribute implements Serializable {

    List<ShopProductAttributeValue> shopProductAttributeValueList;


}
