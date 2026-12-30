package com.ruoyi.shop.model;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.domain.ShopProductCategory;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 商品分类对象 shop_product_category
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_category")
@KeySequence(value = "seq_shop_product_category")
public class ShopProductCategoryModel extends ShopProductCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "商品属性id列表")
    private Long[] parentAttributeId;

    private Long id;

    private String name;

    private Long parentId;

    private String parentName;

    private List<Long> brandList;

    private String alcoholStatus;

    private String categoryCode;

    private String rfidCode;

}




























