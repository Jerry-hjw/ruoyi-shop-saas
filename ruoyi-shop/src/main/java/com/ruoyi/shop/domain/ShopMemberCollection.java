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
 * 商品收藏对象 shop_member_collection
 *
 * @author ruoyi
 * @date 2021-03-17
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_member_collection")
@KeySequence(value = "seq_shop_member_collection")
public class ShopMemberCollection implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 收藏时间
     */
    private Date createTime;

    /**
     * 商品ID
     */
    @Excel(name = "商品ID")
    private Long productId;

    /**
     * 用户ID
     */
    @Excel(name = "用户ID")
    private Long memberId;

    /**
     * 活动类型
     */
    @Excel(name = "活动类型")
    private Integer type;

    /**
     * 仓库类型
     */
    @Excel(name = "仓库类型")
    private Integer warehouseType;

    /**
     * 秒杀活动商品ID
     */
    @Excel(name = "秒杀活动商品ID")
    private Long activityProductId;

    /**
     * 精选活动商品ID
     */
    @Excel(name = "精选活动商品ID")
    private Long seckillProductId;

}
