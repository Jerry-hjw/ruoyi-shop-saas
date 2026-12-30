package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopMember;

public interface ISmcUserService extends IService<ShopMember> {

    ShopMember getMember(String areaCode, String phone);

    boolean forgetPassword(ShopMember shopMember, String password);

}
