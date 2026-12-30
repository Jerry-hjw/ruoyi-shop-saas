package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopAllianceRebate;
import com.ruoyi.shop.mapper.ShopAllianceRebateMapper;
import com.ruoyi.shop.service.IShopAllianceRebateService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 加盟商返利Service业务层处理
 *
 * @author ruoyi
 * @date 2021-12-28
 */
@Service
public class ShopAllianceRebateServiceImpl extends ServiceImpl<ShopAllianceRebateMapper, ShopAllianceRebate> implements IShopAllianceRebateService {

    @Override
    public List<ShopAllianceRebate> getList() {
        return this.baseMapper.getList();
    }
}
