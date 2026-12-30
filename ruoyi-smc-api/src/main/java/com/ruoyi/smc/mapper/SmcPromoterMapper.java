package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.smc.model.SmcPromoterModel;
import com.ruoyi.smc.model.SmcPromoterStatisticsModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface SmcPromoterMapper extends BaseMapper<ShopPromoter> {

    List<SmcPromoterModel> getPromoterList(@Param("distributorId") Long distributorId,
                                           @Param("searchValue") String searchValue);

    List<SmcPromoterStatisticsModel> getPromoterStatisticsList(@Param("distributorId") Long distributorId,
                                                               @Param("startTime") Date startTime,
                                                               @Param("endTime") Date endTime,
                                                               @Param("searchValue") String searchValue,
                                                               @Param("isSortByPriceDesc") Boolean isSortByPriceDesc,
                                                               @Param("isSortByCommissionDesc") Boolean isSortByCommissionDesc);

    int insertPromoter(ShopPromoter promoter);

    String checkIsInDistributor(@Param("distributorId") Long distributorId,
                             @Param("code") String code);

}
