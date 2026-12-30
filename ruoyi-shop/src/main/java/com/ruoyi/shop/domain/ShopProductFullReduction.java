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
import java.util.Date;

/**
 * 产品满减(只针对同商品)对象 shop_product_full_reduction
 * 
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_full_reduction")
@KeySequence(value = "seq_shop_product_full_reduction")
public class ShopProductFullReduction implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 满减价格 */
    @Excel(name = "满减价格")
    private BigDecimal fullPrice;

    /** 优惠价格 */
    @Excel(name = "优惠价格")
    private BigDecimal reducePrice;

    /** 创建时间 */
    private Date createTime;
}
