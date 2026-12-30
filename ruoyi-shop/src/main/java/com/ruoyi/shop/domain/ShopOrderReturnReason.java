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
 * 退货原因对象 shop_order_return_reason
 * 
 * @author ruoyi
 * @date 2021-02-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_order_return_reason")
@KeySequence(value = "seq_shop_order_return_reason")
public class ShopOrderReturnReason implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 退货类型 */
    @Excel(name = "退货类型")
    private String name;

    /** $column.columnComment */
    @Excel(name = "排序")
    private Long sort;

    /** 状态：0-&gt;不启用；1-&gt;启用 */
    @Excel(name = "状态：0-&gt;不启用；1-&gt;启用")
    private Integer status;

    /** 添加时间 */
    private Date createTime;
}
