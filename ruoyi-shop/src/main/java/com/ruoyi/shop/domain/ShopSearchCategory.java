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
 * 查询分类表对象 shop_search_category
 * 
 * @author ruoyi
 * @date 2021-04-25
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_search_category")
@KeySequence(value = "seq_shop_search_category")
public class ShopSearchCategory implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键id */
    @TableId(value = "id")
    private Long id;

    /** 状态 */
    @Excel(name = "状态")
    private Integer status;

    /** 查询分类名 */
    @Excel(name = "查询分类名")
    private String name;

    /** 创建时间 */
    private Date createTime;
}
