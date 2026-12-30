package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.AmountOfMoney;
import com.ruoyi.shop.model.CommissionModel;

import java.util.Date;
import java.util.List;

/**
 * 分销商Service接口
 *
 * @author ruoyi
 * @date 2021-04-06
 */
public interface IShopDistributorService extends IService<ShopDistributor> {

    ShopDistributor getValidById(Long id);

    List<ShopDistributor> getShopDistributors(ShopDistributor shopDistributor);

    List<ShopDistributor> getValidShopDistributors();

    ShopDistributor getShopDistributorById(Long id);

    AmountOfMoney getAmountOfMoney();

    CommissionModel getCommissionModel(Long id);

    ShopDistributor getByInvitationCode(String invitationCode);

    ShopDistributor getByEffectiveInvitationCode(String invitationCode);

    ShopDistributor getByMemberId(Long memberId);

    ShopDistributor getByEffectiveMemberId(Long memberId);

    ShopDistributor getByMemberIdCode(Long memberId);

    ShopDistributor getByMemberIdCodeEffective(Long memberId);

    List<ShopOrder> getDistributorOrderList(ShopOrder shopOrder);

    Long getFranchiseeId(String code);

    Long getFranchiseeId(Long id);

    ShopDistributor getByMemberAndNotRejected(Long shopMemberId);

    Integer getMemberCountByDistributorId(Long id, Date beginTime, Date endTime);

    List<ShopOrder> getMemberOrderList(ShopOrder shopOrder);

    CommissionModel getCommissionModelByMemberId(Long id);

    List<ShopDistributor> getSecDistributorList();

    List<ShopDistributor> getDistributorList();

    void updateDistributorPlatforms(ShopDistributor shopDistributor, ShopMember shopMember, String suffixUrl);

    void approveDistributorPlatforms(ShopDistributor shopDistributor, ShopMember shopMember, String suffixUrl);
}
