package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.model.AmountOfMoney;
import com.ruoyi.shop.model.CommissionModel;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 分销商Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-06
 */
public interface ShopDistributorMapper extends BaseMapper<ShopDistributor> {

    List<ShopDistributor> selectShopDistributors(ShopDistributor shopDistributor);

    AmountOfMoney selectAmountOfMoney();

    CommissionModel selectCommissionModel(@Param("id") Long id);

    /**
     * 通过会员获取所有未被拒绝的分销商
     * @param memberId
     * @return
     */
    ShopDistributor getByMemberAndNotRejected(@Param("memberId")Long memberId);

    Integer getMemberCountByDistributorId(@Param("id") Long id,@Param("beginTime") Date beginTime,@Param("endTime") Date endTime);

    CommissionModel selectCommissionModelByMemberId(@Param("id") Long id);

    Long getFranchiseeId(String code);
    
    Long getFranchiseeIdSec(Long id);

    List<ShopDistributor> getSecDistributorList(@Param("secDistributorIdList") List<Long> secDistributorIdList);

    List<ShopDistributor> getDistributorList();
}
