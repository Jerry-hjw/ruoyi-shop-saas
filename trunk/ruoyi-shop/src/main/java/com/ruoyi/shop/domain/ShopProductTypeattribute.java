package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 产品分类与产品属性关系对象 shop_product_typeattribute
 * 
 * @author ruoyi
 * @date 2020-12-23
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_category_attribute_relation")
//@KeySequence(value = "seq_shop_product_typeattribute")
public class ShopProductTypeattribute implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 产品属性ID */
    @Excel(name = "产品属性ID")
    private Long productAttributeId;

    /** 产品分类ID */
    @Excel(name = "产品分类ID")
    private Long productCategoryId;
}
