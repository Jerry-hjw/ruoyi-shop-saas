package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 商品评论对象 shop_member_comment
 *
 * @author ruoyi
 * @date 2021-06-02
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_comment")
@KeySequence(value = "seq_shop_member_comment")
public class ShopMemberComment implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long memberId;

    /** 活动类型（0普通 1精选 2限时） */
    @Excel(name = "活动类型" , readConverterExp = "0=普通,1=精选,2=限时")
    private Integer type;

    /** 仓库类型（0保税仓 1国内仓 2海外仓） */
    @Excel(name = "仓库类型" , readConverterExp = "0=保税仓,1=国内仓,2=海外仓")
    private Integer warehouseType;

    /** 精选活动商品ID */
    @Excel(name = "精选活动商品ID")
    private Long activityProductId;

    /** 秒杀活动商品ID */
    @Excel(name = "秒杀活动商品ID")
    private Long seckillProductId;

    /** 评论内容 */
    @Excel(name = "评论内容")
    private String commentContent;

    /** 评论星级（1:1级 2:2级 3:3级 4:4级 5:5级） */
    @Excel(name = "评论星级" , readConverterExp = "1=1级,2=2级,3=3级,4=4级,5=5级")
    private Integer commentStar;

    /** 审核状态（0未审核 1审核通过 2审核拒绝） */
    @Excel(name = "审核状态" , readConverterExp = "0=未审核,1=审核通过,2=审核拒绝")
    private Integer auditStatus;

    /** 评论时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 开始时间 */
    @TableField(exist = false)
    private String beginTime;

    /** 结束时间 */
    @TableField(exist = false)
    private String endTime;

    @TableField(exist = false)
    private String productName;

    @TableField(exist = false)
    private BigDecimal productPrice;

    @TableField(exist = false)
    private String memberName;
}
