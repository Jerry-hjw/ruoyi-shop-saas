package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopPromoter;

import java.util.Date;

public interface ISmcPromoterService extends IService<ShopPromoter> {

    ShopPromoter getPromoter(Long memberId, Long distributorId);

    ShopPromoter getPromoterByCode(String code);

    ShopPromoter getEnablePromoter(Long memberId);

    boolean checkIsInDistributor(Long distributorId, String code);

    boolean updateById(String id, Integer status);

    TableDataInfo getPromoterList(Long distributorId, String searchValue, Integer pageIndex, Integer pageSize);

    TableDataInfo getPromoterStatisticsList(Long distributorId, Date startTime, Date endTime, String searchValue, Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc, Integer pageIndex, Integer pageSize);

    boolean insertPromoter(String id, Long memberId, Long distributorId, String promotionCode, String name);

}
