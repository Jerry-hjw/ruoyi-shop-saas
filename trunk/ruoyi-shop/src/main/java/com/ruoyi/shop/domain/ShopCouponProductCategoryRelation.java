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
 * 优惠券和产品分类关系对象 shop_coupon_product_category_relation
 *
 * @author ruoyi
 * @date 2020-12-28
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_coupon_product_category_relation")
@KeySequence(value = "seq_shop_coupon_product_category_relation")
public class ShopCouponProductCategoryRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * $column.columnComment
     */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private Long couponId;

    /**
     * $column.columnComment
     */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private Long productCategoryId;

    /**
     * 产品分类名称
     */
    @Excel(name = "产品分类名称")
    private String productCategoryName;

    /**
     * 父分类名称
     */
    @Excel(name = "父分类名称")
    private String parentCategoryName;

    /**
     * 創建時間
     */
    @Excel(name = "創建時間")
    private Date createTime;

}
