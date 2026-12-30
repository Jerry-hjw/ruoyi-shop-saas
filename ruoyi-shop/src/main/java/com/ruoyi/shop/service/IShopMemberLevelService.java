package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopMemberLevel;

import java.math.BigDecimal;

/**
 * 会员等级Service接口
 *
 * @author ruoyi
 * @date 2021-04-16
 */
public interface IShopMemberLevelService extends IService<ShopMemberLevel> {

    void updateLevelByMemberId(Long memberId);

    ShopMemberLevel getByMemberId(Long memberId);

    BigDecimal getOrderPriceByMemberId(Long memberId,BigDecimal price);

}
