package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.*;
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
 * 会员等级对象 shop_member_level
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_level")
@KeySequence(value = "seq_shop_member_level")
public class ShopMemberLevel implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 等级名称
     */
    @Excel(name = "等级名称")
    private String name;

    /**
     * 积分等级（达到该等级所需积分）
     */
    @Excel(name = "积分等级")
    private Long growthPoint;

    /**
     * 注释
     */
    @Excel(name = "注释")
    private String note;

    /**
     * 消费折扣%（例：80%）
     */
    @Excel(name = "消费折扣%", readConverterExp = "例=：80%")
    private BigDecimal discountRate;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 积分回馈倍率 （例：2倍、3倍）
     */
    @Excel(name = "积分回馈倍率 ", readConverterExp = "例=：2倍、3倍")
    @TableField(updateStrategy = FieldStrategy.IGNORED) // 之前的數據可以被 Null 覆蓋
    private BigDecimal returnTimes;

}
