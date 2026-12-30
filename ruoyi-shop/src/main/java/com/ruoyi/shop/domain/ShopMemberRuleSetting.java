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
import java.math.BigDecimal;

/**
 * 会员积分成长规则对象 shop_member_rule_setting
 * 
 * @author ruoyi
 * @date 2021-03-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_rule_setting")
@KeySequence(value = "seq_shop_member_rule_setting")
public class ShopMemberRuleSetting implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 连续签到天数 */
    @Excel(name = "连续签到天数")
    private Long continueSignDay;

    /** 连续签到赠送数量 */
    @Excel(name = "连续签到赠送数量")
    private Long continueSignPoint;

    /** 每消费多少元获取1个点 */
    @Excel(name = "每消费多少元获取1个点")
    private BigDecimal consumePerPoint;

    /** 最低获取点数的订单金额 */
    @Excel(name = "最低获取点数的订单金额")
    private BigDecimal lowOrderAmount;

    /** 每笔订单最高获取点数 */
    @Excel(name = "每笔订单最高获取点数")
    private Long maxPointPerOrder;

    /** 类型：0-&gt;积分规则；1-&gt;成长值规则 */
    @Excel(name = "类型：0-&gt;积分规则；1-&gt;成长值规则")
    private Integer type;
}
