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
 * 优选专区和产品关系对象 shop_prefrence_area_product_relation
 * 
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_prefrence_area_product_relation")
@KeySequence(value = "seq_shop_prefrence_area_product_relation")
public class ShopPrefrenceAreaProductRelation implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 区域ID */
    @Excel(name = "区域ID")
    private Long prefrenceAreaId;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 创建时间 */
    private Date createTime;
}
