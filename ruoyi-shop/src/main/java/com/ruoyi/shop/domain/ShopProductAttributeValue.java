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
 * 存储产品参数信息的对象 shop_product_attribute_value
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_attribute_value")
@KeySequence(value = "seq_shop_product_attribute_value")
public class ShopProductAttributeValue implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 商品属性ID */
    @Excel(name = "商品属性ID")
    private Long productAttributeId;

    /** 手动添加规格或参数的值，参数单值，规格有多个时以逗号隔开 */
    @Excel(name = "手动添加规格或参数的值，参数单值，规格有多个时以逗号隔开")
    private String value;

    /** 创建时间 */
    private Date createTime = new Date();

    /** 商品仓库ID */
    private Long productWarehouseId;

    /** 仓库类型 */
    private Integer warehouseType;

}
