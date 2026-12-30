package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.AreaModel;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.domain.ShopMember;

import java.util.List;

/**
 * 【加盟商】Service接口
 *
 * @author ruoyi
 * @date 2021-12-24
 */
public interface IShopFranchiseeService extends IService<ShopFranchisee> {

    List<ShopMember> getMemberList(Integer type);

    List<ErpArea> getProvinceList(Integer type);

    List<AreaModel> getCityList(Integer type);

    ShopFranchisee getFranchiseeById(Long id);

    List<ShopFranchisee> getList(ShopFranchisee shopFranchisee);

    ShopFranchisee getByMemberId(Long memberId);
}
