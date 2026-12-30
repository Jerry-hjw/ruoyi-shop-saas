package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopMemberReceiveAddress;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 会员收货地址Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-09
 */
public interface ShopMemberReceiveAddressMapper extends BaseMapper<ShopMemberReceiveAddress> {

    void updateByDefaultSelected(@Param("selected") Integer selected, @Param("memberId") Long memberId);

    List<ShopMemberReceiveAddress> getReceiveAddressList(@Param("memberId") Long memberId, @Param("pageSize") Integer pageSize, @Param("currentPage") Integer currentPage);

    Integer getCountByMemberId(@Param("memberId") Long memberId);

    Integer modifyReceiveAddressDefaultSetting(@Param("id") Long id,@Param("defaultStatus") Integer defaultStatus);

}
