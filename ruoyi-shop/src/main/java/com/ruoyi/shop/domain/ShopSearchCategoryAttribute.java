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
 * 查询分类属性对象 shop_search_category_attribute
 * 
 * @author ruoyi
 * @date 2021-04-25
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_search_category_attribute")
@KeySequence(value = "seq_shop_search_category_attribute")
public class ShopSearchCategoryAttribute implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 查询分类id */
    private Long searchCategoryId;

    /** 状态（0 无效， 1 有效） */
    @Excel(name = "状态" , readConverterExp = "0=,无=效，,1=,有=效")
    private Integer status;

    /** 查询分类属性名 */
    @Excel(name = "查询分类属性名")
    private String name;

    /** 创建时间 */
    private Date createTime;
}
