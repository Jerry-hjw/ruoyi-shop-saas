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
import java.util.Date;


/**
 * 优惠券使用、领取历史对象 shop_coupon_history
 *
 * @author ruoyi
 * @date 2021-02-26
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_coupon_history")
@KeySequence(value = "seq_shop_coupon_history")
public class ShopCouponHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 优惠券ID
     */
    @Excel(name = "优惠券ID")
    private Long couponId;

    /**
     * 会员ID
     */
    @Excel(name = "会员ID")
    private Long memberId;

    /**
     * 优惠码
     */
    @Excel(name = "优惠码")
    private String couponCode;

    /**
     * 领取人昵称
     */
    @Excel(name = "领取人昵称")
    private String memberNickname;

    /**
     * 获取类型：0->后台赠送；1->主动获取
     */
    @Excel(name = "获取类型")
    private Integer fetchType;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 使用状态：0->未使用；1->已使用；2->已过期
     */
    @Excel(name = "使用状态")
    private Integer useStatus;

    /**
     * 使用时间
     */
    @Excel(name = "使用时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date useTime;

    /**
     * 订单编号
     */
    @Excel(name = "订单编号")
    private Long orderId;

    /**
     * 订单号码
     */
    @Excel(name = "订单号码")
    private String orderSn;

    @TableField(exist = false)
    private Date endTime;

    @TableField(exist = false)
    private String phone;
}
