package com.ruoyi.shop.model;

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
 * 商品属性参数对象 shop_product_attribute
 * 
 * @author ruoyi
 * @date 2020-12-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_attribute")
//@KeySequence(value = "seq_shop_product_attribute")
public class ShopProductAttributeModel implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 商品属性分类id */
    private Long productAttributeCategoryId;

    /** 商品属性分类名称 */
    private String attributeTypeName;

    /** 规格名或者参数名 */
    @Excel(name = "规格名或者参数名")
    private String name;

    /** 属性选择类型：0-&gt;唯一；1-&gt;单选；2-&gt;多选 */
    @Excel(name = "属性选择类型：0-&gt;唯一；1-&gt;单选；2-&gt;多选")
    private Integer selectType;

    /** 属性录入方式：0-&gt;手工录入；1-&gt;从列表中选取 */
    @Excel(name = "属性录入方式：0-&gt;手工录入；1-&gt;从列表中选取")
    private Integer inputType;

    /** 可选值列表，以逗号隔开 */
    @Excel(name = "可选值列表，以逗号隔开")
    private String inputList;

    /** 排序字段：最高的可以单独上传图片 */
    @Excel(name = "排序字段：最高的可以单独上传图片")
    private Long sort;

    /** 分类筛选样式：1-&gt;普通；1-&gt;颜色 */
    @Excel(name = "分类筛选样式：1-&gt;普通；1-&gt;颜色")
    private Integer filterType;

    /** 检索类型；0-&gt;不需要进行检索；1-&gt;关键字检索；2-&gt;范围检索 */
    @Excel(name = "检索类型；0-&gt;不需要进行检索；1-&gt;关键字检索；2-&gt;范围检索")
    private Integer searchType;

    /** 相同属性产品是否关联；0-&gt;不关联；1-&gt;关联 */
    @Excel(name = "相同属性产品是否关联；0-&gt;不关联；1-&gt;关联")
    private Integer relatedStatus;

    /** 是否支持手动新增；0-&gt;不支持；1-&gt;支持 */
    @Excel(name = "是否支持手动新增；0-&gt;不支持；1-&gt;支持")
    private Integer handAddStatus;

    /** 属性的类型；0-&gt;规格；1-&gt;参数 */
    @Excel(name = "属性的类型；0-&gt;规格；1-&gt;参数")
    private Integer type;
}
