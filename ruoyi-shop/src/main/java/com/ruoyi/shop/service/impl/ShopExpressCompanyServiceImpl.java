package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopExpressCompany;
import com.ruoyi.shop.mapper.ShopExpressCompanyMapper;
import com.ruoyi.shop.service.IShopExpressCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 快递公司Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-30
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ShopExpressCompanyServiceImpl extends ServiceImpl<ShopExpressCompanyMapper, ShopExpressCompany> implements IShopExpressCompanyService {

    @Override
    public List<ShopExpressCompany> getByCompanyName(String companyName) {
        return baseMapper.getByCompanyName(companyName);
    }

    @Override
    public List<ShopExpressCompany> getByCompanyShortName(String companyShortName) {
        return baseMapper.getByCompanyShortName(companyShortName);
    }
}
