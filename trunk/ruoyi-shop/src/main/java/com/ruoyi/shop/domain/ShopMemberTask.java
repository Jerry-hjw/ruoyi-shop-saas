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

/**
 * 会员任务对象 shop_member_task
 * 
 * @author ruoyi
 * @date 2021-03-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_task")
@KeySequence(value = "seq_shop_member_task")
public class ShopMemberTask implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private String name;

    /** 赠送成长值 */
    @Excel(name = "赠送成长值")
    private Long growth;

    /** 赠送积分 */
    @Excel(name = "赠送积分")
    private Long intergration;

    /** 任务类型：0-&gt;新手任务；1-&gt;日常任务 */
    @Excel(name = "任务类型：0-&gt;新手任务；1-&gt;日常任务")
    private Integer type;
}
