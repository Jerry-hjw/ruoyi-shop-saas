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
import java.util.Date;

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
public class ShopProductCategory implements Serializable {

private static final long serialVersionUID=1L;


    /** 商品类别ID */
    @TableId(value = "id")
    private Long id;

    /** 商品类别名称 */
    @Excel(name = "商品类别名称")
    private String name;

    /** 上级分类的编号：0表示一级分类 */
    @Excel(name = "上级分类的编号：0表示一级分类")
    private Long parentId;

    /** 显示顺序 */
    @Excel(name = "显示顺序")
    private Long sort;

    /** 是否显示在导航栏：0-&gt;不显示；1-&gt;显示 */
    @Excel(name = "是否显示在导航栏：0-&gt;不显示；1-&gt;显示")
    private String navStatus;

    /** 显示状态：0-&gt;不显示；1-&gt;显示 */
    @Excel(name = "显示状态：0-&gt;不显示；1-&gt;显示")
    private String showStatus;

    /** 类别图标 */
    @Excel(name = "类别图标")
    private String icon;

    /** PC类别图标 */
    @Excel(name = "PC类别图标")
    private String pcIcon;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 关键字 */
    @Excel(name = "关键字")
    private String keywords;

    /** 数量单位 */
    @Excel(name = "数量单位")
    private String productUnit;

    /** 商品数量 */
    @Excel(name = "商品数量")
    private Long productCount;

    /** 分类级别：0-&gt;1级；1-&gt;2级 */
    @Excel(name = "分类级别：0-&gt;1级；1-&gt;2级")
    private Long categoryLevel;

    /** 商品分类创建时间 */
    private Date createTime;

    private String brandIdList;

    private String categoryCode;

    /** 是否酒类：0-&gt;不是；1-&gt;是 */
    @Excel(name = "是否酒类：0-&gt;不是；1-&gt;是")
    private String alcoholStatus;

    /** 酒类rfid code */
    @Excel(name = "酒类RFID CODE")
    private String rfidCode;
}
