package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopMemberLevel;
import com.ruoyi.shop.mapper.ShopMemberLevelMapper;
import com.ruoyi.shop.service.IShopMemberLevelService;
import com.ruoyi.shop.service.IShopMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员等级Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Service
public class ShopMemberLevelServiceImpl extends ServiceImpl<ShopMemberLevelMapper, ShopMemberLevel> implements IShopMemberLevelService {

    @Autowired
    private IShopMemberService shopMemberService;


    @Override
    public void updateLevelByMemberId(Long memberId) {
        ShopMember shopMember = shopMemberService.getById(memberId);
        LambdaQueryWrapper<ShopMemberLevel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.le(ShopMemberLevel::getGrowthPoint, shopMember.getHistoryIntegration());
        queryWrapper.orderByDesc(ShopMemberLevel::getGrowthPoint);
        List<ShopMemberLevel> shopMemberLevelList = this.list(queryWrapper);
        if (shopMemberLevelList.size() > 0) {
            ShopMemberLevel shopMemberLevel = shopMemberLevelList.get(0);
            if (!shopMemberLevel.getId().equals(shopMember.getMemberLevelId())) {
                shopMember.setMemberLevelId(shopMemberLevel.getId());
                shopMemberService.updateById(shopMember);
            }
        }
    }

    @Override
    public ShopMemberLevel getByMemberId(Long memberId) {
        return baseMapper.getByMemberId(memberId);
    }

    @Override
    public BigDecimal getOrderPriceByMemberId(Long memberId, BigDecimal price) {
        ShopMemberLevel shopMemberLevel = this.getByMemberId(memberId);
        if (shopMemberLevel != null && shopMemberLevel.getDiscountRate() != null) {
            return price.multiply(shopMemberLevel.getDiscountRate().multiply(new BigDecimal("0.01")));
        }
        return BigDecimal.ZERO;
    }
}
