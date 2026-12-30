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
 * 组合商品对象 shop_product_combin_removable
 * 
 * @author ruoyi
 * @date 2021-12-07
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_combin_removable")
@KeySequence(value = "seq_shop_product_combin_removable")
public class ShopProductCombinRemovable implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 删除状态：0-&gt;未删除；1-&gt;已删除 */
    @Excel(name = "删除状态：0-&gt;未删除；1-&gt;已删除")
    private Integer deleteStatus;

    /** 创建时间 */
    private Date createTime;

    /** 主商品 */
    @Excel(name = "主商品")
    private Long productMainId;

    /** 组合商品 */
    @Excel(name = "组合商品")
    private Long productCombinId;

    /** 主商品所需数量(库存) */
    @Excel(name = "主商品所需数量(库存)")
    private Integer productMainStock;

    /** 组合商品所需数量(库存) */
    @Excel(name = "组合商品所需数量(库存)")
    private Integer productCombinStock;

    /** 组合商品规格ID */
    @Excel(name = "组合商品规格ID")
    private Long productCombinSkuId;

    /** 商品仓库类型 */
    @Excel(name = "商品仓库类型")
    private Integer warehouseType;
}
