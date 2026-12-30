package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.smc.model.SmcMemberModel;
import com.ruoyi.smc.model.SmcMemberStatisticsModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Repository
public interface SmcMemberMapper extends BaseMapper<ShopMember> {

    Integer getExpandMemberQty(@Param("id") Long id, @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);
    Integer getPromoterExpandMemberQty(@Param("id") String id, @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    List<SmcMemberModel> getMemberList(@Param("id") Long id,
                                       @Param("promoterId") String promoterId,
                                       @Param("memberType") Integer memberType,
                                       @Param("startTime") Date startTime,
                                       @Param("endTime") Date endTime,
                                       @Param("searchValue") String searchValue);

    List<SmcMemberStatisticsModel> getMemberStatisticsList(@Param("id") Long id,
                                                           @Param("promoterId") String promoterId,
                                                           @Param("memberType") Integer memberType,
                                                           @Param("startTime") Date startTime,
                                                           @Param("endTime") Date endTime,
                                                           @Param("searchValue") String searchValue,
                                                           @Param("isSortByPriceDesc") Boolean isSortByPriceDesc,
                                                           @Param("isSortByCommissionDesc") Boolean isSortByCommissionDesc);

}
