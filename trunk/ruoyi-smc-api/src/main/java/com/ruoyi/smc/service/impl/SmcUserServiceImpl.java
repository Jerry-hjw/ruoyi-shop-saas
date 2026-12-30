package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.smc.mapper.SmcUserMapper;
import com.ruoyi.smc.service.ISmcUserService;
import org.springframework.stereotype.Service;

@Service
public class SmcUserServiceImpl extends ServiceImpl<SmcUserMapper, ShopMember> implements ISmcUserService {

    @Override
    public ShopMember getMember(String areaCode, String phone) {
        return selectMember(areaCode, phone);
    }

    @Override
    public boolean forgetPassword(ShopMember shopMember, String password) {
        shopMember.setPassword(password);
        return this.updateById(shopMember);
    }


    //===================================private===============================
    private ShopMember selectMember(String areaCode, String phone){
        LambdaQueryWrapper<ShopMember> queryWrapper = new LambdaQueryWrapper<ShopMember>();
        queryWrapper.eq(ShopMember::getPhone,phone);
        queryWrapper.eq(ShopMember::getAreaCode,areaCode);
        return this.getOne(queryWrapper);
    }
}
