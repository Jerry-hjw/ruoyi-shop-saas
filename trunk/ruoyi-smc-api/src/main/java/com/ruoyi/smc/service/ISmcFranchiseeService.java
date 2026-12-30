package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopFranchisee;

/**
 *  【SMC 加盟商】Service接口
 */
public interface ISmcFranchiseeService extends IService<ShopFranchisee> {

    ShopFranchisee getByMemberId(Long memberId);

}
