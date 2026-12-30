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
 * 产品属性分类对象 shop_product_attribute_type
 * 
 * @author ruoyi
 * @date 2020-12-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_attribute_category")
//@KeySequence(value = "seq_shop_product_attributeType")
public class ShopProductAttributeType implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 类别名称 */
    @Excel(name = "类别名称")
    private String name;

    /** 属性数量 */
    @Excel(name = "属性数量")
    private Long attributeCount;

    /** 参数数量 */
    @Excel(name = "参数数量")
    private Long paramCount;
}
