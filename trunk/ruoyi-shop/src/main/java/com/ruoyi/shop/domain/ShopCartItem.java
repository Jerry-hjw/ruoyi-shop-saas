package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 购物车对象 shop_cart_item
 *
 * @author ruoyi
 * @date 2021-03-16
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_cart_item")
@KeySequence(value = "seq_shop_cart_item")
public class ShopCartItem implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Long productId;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Long productSkuId;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Long memberId;

    /** 购买数量 */
    @Excel(name = "购买数量")
    private Long quantity;

    /** 添加到购物车的价格 */
    @Excel(name = "添加到购物车的价格")
    private BigDecimal price;

    /** 商品主图 */
    @Excel(name = "商品主图")
    private String productPic;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 商品副标题（卖点） */
    @Excel(name = "商品副标题" , readConverterExp = "卖=点")
    private String productSubTitle;

    /** 商品sku条码 */
    @Excel(name = "商品sku条码")
    private String productSkuCode;

    /** 会员昵称 */
    @Excel(name = "会员昵称")
    private String memberNickname;

    /** 创建时间 */
    @Excel(name = "创建时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createDate;

    /** 修改时间 */
    @Excel(name = "修改时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifyDate;

    /** 是否删除 */
    @Excel(name = "是否删除")
    private Integer deleteStatus;

    /** 商品分类 */
    @Excel(name = "商品分类")
    private Long productCategoryId;

    /** $column.columnComment */
    @Excel(name = "商品分类")
    private String productBrand;

    /** $column.columnComment */
    @Excel(name = "商品分类")
    private String productSn;

    /** 商品销售属性:[{"key":"颜色","value":"颜色"},{"key":"容量","value":"4G"}] */
    @Excel(name = "商品销售属性")
    private String productAttr;

    /** 仓库类型 */
    private Integer warehouseType;

    /** 商品仓库信息ID */
    private Long productWarehouseId;

    /** 精选活动商品ID */
    private Long activityProductId;

    /** 秒杀商品ID */
    private Long seckillProductId;

    /** 活动类型 0：普通商品；1：精选活动；2：秒杀商品*/
    private Integer activityType;

    /**
     * 单品：0，套装：1
     */
    private Integer productType;


    /** 会员价（用于订单详细记录） */
    @TableField(exist = false)
    private BigDecimal memberPrice;


    /**
     * 暂时存放仓库商品信息
     */
    @TableField(exist = false)
    List<ErpWarehouseProducts> erpWarehouseProductsList;

}
