package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopHomeBrand;
import com.ruoyi.shop.mapper.ShopHomeBrandMapper;
import com.ruoyi.shop.service.IShopHomeBrandService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 首页推荐品牌Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-30
 */
@Service
public class ShopHomeBrandServiceImpl extends ServiceImpl<ShopHomeBrandMapper, ShopHomeBrand> implements IShopHomeBrandService {

    @Override
    public List<Long> getHomeByBrandId() {
        return baseMapper.getHomeByBrandId();
    }

    @Override
    public void deleteByBrandId(Long id) {
        baseMapper.deleteByBrandId(id);
    }

    @Override
    public List<ShopHomeBrand> getHomeBrandBybrandId(Long id) {
        return baseMapper.getHomeBrandBybrandId(id);
    }
}
