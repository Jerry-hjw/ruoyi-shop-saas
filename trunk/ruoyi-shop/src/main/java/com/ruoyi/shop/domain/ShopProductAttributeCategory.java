package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 产品属性分类对象 shop_product_attribute_category
 * 
 * @author ruoyi
 * @date 2020-12-23
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_attribute_category")
@KeySequence(value = "seq_shop_product_attribute_category")
public class ShopProductAttributeCategory implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 名称 */
    @Excel(name = "名称")
    private String name;

    /** 属性数量 */
    @Excel(name = "属性数量")
    private Long attributeCount;

    /** 参数数量 */
    @Excel(name = "参数数量")
    private Long paramCount;

    /** 创建时间 */
    private Date createTime;
}
