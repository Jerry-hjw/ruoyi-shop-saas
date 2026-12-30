package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.mapper.ShopPromoterMapper;
import com.ruoyi.shop.model.ShopPromoterModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author ligenlin
 * @create 2022-05:06-14:16
 */
@Service
public class IShopPromoterServiceImpl extends ServiceImpl<ShopPromoterMapper, ShopPromoter> implements IShopPromoterService {

    @Autowired
    private ShopPromoterMapper promoterMapper;

    @Override
    public ShopPromoter findByPromoter(String promoter) {
        ShopPromoter model = baseMapper.selectOne(new LambdaQueryWrapper<ShopPromoter>()
                .eq(ShopPromoter::getPromotionCode, promoter)
                .eq(ShopPromoter::getStatus,1));
            return model;
    }

    @Override
    public List<ShopPromoterModel> findAll() {
        return baseMapper.findAll();
    }

    @Override
    public ShopPromoter getEnablePromoter(Long memberId) {
        LambdaQueryWrapper<ShopPromoter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopPromoter::getMemberId,memberId);
        queryWrapper.eq(ShopPromoter::getStatus, 1);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ShopPromoter> getValidByDistributor(Long distributorId) {
        LambdaQueryWrapper<ShopPromoter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopPromoter::getDistributorId,distributorId);
        queryWrapper.eq(ShopPromoter::getStatus, 1);
        return this.list(queryWrapper);
    }

    @Override
    public ShopPromoter getValidPromoter(Long memberId) {
        return promoterMapper.getValidPromoter(memberId);
    }

    @Override
    public List<ShopPromoter> getValidPromoterList() {
        return promoterMapper.getValidPromoterList();
    }

    @Override
    public ShopPromoter getPromoter(Long memberId, Long distributorId) {
        LambdaQueryWrapper<ShopPromoter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopPromoter::getMemberId,memberId);
        queryWrapper.eq(ShopPromoter::getDistributorId, distributorId);
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean checkIsInDistributor(Long distributorId, String code) {
        String promoterId = promoterMapper.checkIsInDistributor(distributorId, code);
        return promoterId != null;
    }

    @Override
    public boolean insertPromoter(String id, Long memberId, Long distributorId, String promotionCode, String name) {
        ShopPromoter promoter = new ShopPromoter();
        promoter.setId(id);
        promoter.setMemberId(memberId);
        promoter.setDistributorId(distributorId);
        promoter.setPromotionCode(promotionCode);
        promoter.setStatus(1);
        promoter.setName(name);
        return  promoterMapper.insertPromoter(promoter) > 0;
    }
}
