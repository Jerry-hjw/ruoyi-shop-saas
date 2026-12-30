package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopMemberLevel;
import org.apache.ibatis.annotations.Param;

/**
 * 会员等级Mapper接口
 *
 * @author ruoyi
 * @date 2020-12-22
 */
public interface ShopMemberLevelMapper extends BaseMapper<ShopMemberLevel> {

    ShopMemberLevel getByMemberId(@Param("memberId") Long memberId);

}
