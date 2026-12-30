package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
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
 * 会员统计信息对象 shop_member_statistics_info
 * 
 * @author ruoyi
 * @date 2021-03-09
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_statistics_info")
@KeySequence(value = "seq_shop_member_statistics_info")
public class ShopMemberStatisticsInfo implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** $column.columnComment */
    @Excel(name = "${comment}" , readConverterExp = "$column.readConverterExp()")
    private Long memberId;

    /** 累计消费金额 */
    @Excel(name = "累计消费金额")
    private BigDecimal consumeAmount;

    /** 订单数量 */
    @Excel(name = "订单数量")
    private Long orderCount;

    /** 优惠券数量 */
    @Excel(name = "优惠券数量")
    private Long couponCount;

    /** 评价数 */
    @Excel(name = "评价数")
    private Long commentCount;

    /** 退货数量 */
    @Excel(name = "退货数量")
    private Long returnOrderCount;

    /** 登录次数 */
    @Excel(name = "登录次数")
    private Long loginCount;

    /** 关注数量 */
    @Excel(name = "关注数量")
    private Long attendCount;

    /** 粉丝数量 */
    @Excel(name = "粉丝数量")
    private Long fansCount;

    /** $column.columnComment */
    @Excel(name = "粉丝数量")
    private Long collectProductCount;

    /** $column.columnComment */
    @Excel(name = "粉丝数量")
    private Long collectSubjectCount;

    /** $column.columnComment */
    @Excel(name = "粉丝数量")
    private Long collectTopicCount;

    /** $column.columnComment */
    @Excel(name = "粉丝数量")
    private Long collectCommentCount;

    /** $column.columnComment */
    @Excel(name = "粉丝数量")
    private Long inviteFriendCount;

    /** 最后一次下订单时间 */
    @Excel(name = "最后一次下订单时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date recentOrderTime;
}
