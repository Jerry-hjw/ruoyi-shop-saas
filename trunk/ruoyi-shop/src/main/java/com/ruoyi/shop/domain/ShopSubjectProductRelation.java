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
 * 专题商品关系对象 shop_subject_product_relation
 * 
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_subject_product_relation")
@KeySequence(value = "seq_shop_subject_product_relation")
public class ShopSubjectProductRelation implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 专题对象ID */
    @Excel(name = "专题对象ID")
    private Long subjectId;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 创建时间 */
    private Date createTime;
}
