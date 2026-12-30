package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.mapper.ShopFranchiseeMapper;
import com.ruoyi.smc.service.ISmcFranchiseeService;
import org.springframework.stereotype.Service;

@Service
public class SmcFranchiseeServiceImpl extends ServiceImpl<ShopFranchiseeMapper, ShopFranchisee> implements ISmcFranchiseeService {

    @Override
    public ShopFranchisee getByMemberId(Long memberId) {
        LambdaQueryWrapper<ShopFranchisee> queryWrapper = new LambdaQueryWrapper<ShopFranchisee>();
        queryWrapper.eq(ShopFranchisee::getMemberId, memberId);
        return this.getOne(queryWrapper);
    }
}
