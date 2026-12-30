package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopChangeProductPriceDetailComposite;
import com.ruoyi.shop.mapper.ShopChangeProductPriceDetailCompositeMapper;
import com.ruoyi.shop.service.IShopChangeProductPriceDetailCompositeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 改价单详情（复合商品）Service业务层处理
 *
 * @author ruoyi
 * @date 2022-02-28
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopChangeProductPriceDetailCompositeServiceImpl extends ServiceImpl<ShopChangeProductPriceDetailCompositeMapper, ShopChangeProductPriceDetailComposite> implements IShopChangeProductPriceDetailCompositeService {

    private final ShopChangeProductPriceDetailCompositeMapper changeProductPriceDetailCompositeMapper;

    @Override
    public List<ShopChangeProductPriceDetailComposite> getModelListById(Long changeProductPriceId, Long changeProductPriceDetailId) {
        return this.changeProductPriceDetailCompositeMapper.getModelListById(changeProductPriceId, changeProductPriceDetailId);
    }

}
