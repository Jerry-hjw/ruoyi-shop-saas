package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.smc.mapper.SmcDistributorMapper;
import com.ruoyi.smc.model.SmcCommissionModel;
import com.ruoyi.smc.service.ISmcDistributorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SmcDistributorServiceImpl extends ServiceImpl<SmcDistributorMapper, ShopDistributor> implements ISmcDistributorService {

    @Autowired
    private SmcDistributorMapper distributorMapper;

    @Override
    public ShopDistributor getByCode(String code) {
        LambdaQueryWrapper<ShopDistributor> queryWrapper = new LambdaQueryWrapper<ShopDistributor>();
        queryWrapper.eq(ShopDistributor::getDistributorCode, code);
        return this.getOne(queryWrapper);
    }

}
