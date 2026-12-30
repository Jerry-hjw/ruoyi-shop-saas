package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.ShopMemberModel;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 商城会员Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-09
 */
public interface ShopMemberMapper extends BaseMapper<ShopMember> {

    @MapKey("name")
    List<Map<String,Object>> getMemberLevel();


    /**
     * 修改用户分销商ID
     *
     * @param id shopMemberID
     * @param distributorId 分销商ID
     * @return 结果
     */
     int updateDistributorId(@Param("id") Long id, @Param("distributorId") Long distributorId);

//    /**
//     * 通过分销商ID查询用户
//     *
//     * @param distributorId 分销商ID
//     * @return 用户对象信息
//     */
//     ShopMember selectUserByDistributorId(Long distributorId);

     int updateDistributorIdNull(@Param("distributorId") Long distributorId);

    List<ShopMember> selectRecommendMember(ShopMember shopMember);

    List<ShopMember> findList(ShopMemberModel queryForm);
}
