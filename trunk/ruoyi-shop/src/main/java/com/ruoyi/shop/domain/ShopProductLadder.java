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
 * 产品阶梯价格(只针对同商品)对象 shop_product_ladder
 * 
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_ladder")
@KeySequence(value = "seq_shop_product_ladder")
public class ShopProductLadder implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 满足的商品数量 */
    @Excel(name = "满足的商品数量")
    private Long count;

    /** 折扣 */
    @Excel(name = "折扣")
    private BigDecimal discount;

    /** 折后价格 */
    @Excel(name = "折后价格")
    private BigDecimal price;

    /** 创建时间 */
    private Date createTime;
}
