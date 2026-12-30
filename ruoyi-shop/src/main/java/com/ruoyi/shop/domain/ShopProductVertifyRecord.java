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
 * 商品审核记录对象 shop_product_vertify_record
 * 
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product_vertify_record")
@KeySequence(value = "seq_shop_product_vertify_record")
public class ShopProductVertifyRecord implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 创建时间 */
    private Date createTime;

    /** 审核人 */
    @Excel(name = "审核人")
    private String vertifyMan;

    /** 状态 */
    @Excel(name = "状态")
    private Integer status;

    /** 反馈详情 */
    @Excel(name = "反馈详情")
    private String detail;
}
