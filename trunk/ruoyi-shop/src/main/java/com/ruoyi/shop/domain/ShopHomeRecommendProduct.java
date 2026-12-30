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
import java.math.BigDecimal;

/**
 * 人气推荐商品对象 shop_home_recommend_product
 *
 * @author ruoyi
 * @date 2021-03-03
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_home_recommend_product")
@KeySequence(value = "seq_shop_home_recommend_product")
public class ShopHomeRecommendProduct implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 商品编号 */
    @Excel(name = "商品编号")
    private Long productId;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 推荐状态 */
    @Excel(name = "推荐状态")
    private Integer recommendStatus;

    /** 排序 */
    @Excel(name = "排序")
    private Integer sort;

    private Integer warehouseType;

    private BigDecimal price;

    private BigDecimal originalPrice;
}
