package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.model.ShopPromoterModel;

import java.util.List;

/**
 * @author ligenlin
 * @create 2022-05:06-14:15
 */
public interface IShopPromoterService extends IService<ShopPromoter> {

    ShopPromoter findByPromoter(String promoter);

    List<ShopPromoterModel> findAll();

    ShopPromoter getEnablePromoter(Long memberId);

    List<ShopPromoter> getValidByDistributor(Long distributorId);

    //分销商也必须是有效的
    ShopPromoter getValidPromoter(Long memberId);

    //分销商也必须是有效的
    List<ShopPromoter> getValidPromoterList();

    ShopPromoter getPromoter(Long memberId, Long distributorId);

    boolean checkIsInDistributor(Long distributorId, String code);

    boolean insertPromoter(String id, Long memberId, Long distributorId, String promotionCode, String name);
}
