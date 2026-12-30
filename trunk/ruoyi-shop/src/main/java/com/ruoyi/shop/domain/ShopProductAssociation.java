package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 商品与商品关联表对象 shop_product_association
 *
 * @author ruoyi
 * @date 2022-02-10
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_association")
@KeySequence(value = "seq_shop_product_association")
public class ShopProductAssociation implements Serializable {

private static final long serialVersionUID=1L;


    /** 组合商品ID */
    @Excel(name = "组合商品ID")
    private Long productId;

    /** 捆绑组合商品ID */
    @Excel(name = "捆绑组合商品ID")
    private Long bundledProductId;

    private Integer warehouseType;
}
