package com.ruoyi.shop.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 积分规则 Model
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ShopIntegrationConfigModel implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 每日登录（积分获取）
     * 会员每日登录赠送的积分，每天仅第一次登录可获得积分
     */
    private String loginEveryDay;

    /**
     * 商品评论（积分获取）
     * 会员每次发布商品评论赠送的积分
     */
    private String productComment;

    /**
     * 会员注册（积分获取）
     * 会员注册时赠送积分
     */
    private String memberRegister;

    /**
     * 订单积分（积分获取）
     * 每消费 X 元 可获得的积分  金额不足1积分部分将自动省去
     */
    private String orderChangeIntegration;

    /**
     * 积分抵扣（积分兑换）
     * 每一元需要抵扣的积分数量
     */
    private String deductionPerAmount;

    /**
     * 积分抵扣比例（积分兑换）
     * 每笔订单最高抵用百分比
     */
    private String maxPercentPerOrder;

    /**
     * 积分抵扣最小单位（积分兑换）
     * 每次使用积分最小单位
     */
    private String useUnit;

    /**
     * 是否可以和优惠券同用（0->不可以；1->可以）
     */
    private String couponStatus;

    /**
     * 积分类型（0->获取积分；1->兑换积分）
     */
    private Integer type;

}

