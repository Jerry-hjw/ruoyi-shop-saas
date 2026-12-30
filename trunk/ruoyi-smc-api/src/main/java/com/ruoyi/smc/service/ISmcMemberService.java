package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopMember;

import java.util.Date;

public interface ISmcMemberService extends IService<ShopMember> {

    Integer getExpandMemberQty(Long distributorId, Date beginDate, Date endDate);

    Integer getPromoterExpandMemberQty(String promoterId, Date beginDate, Date endDate);

    TableDataInfo getList(Long id, String promoterId, Integer pageIndex, Integer pageSize, Date startTime, Date endTime, Integer memberType, String searchValue);

    TableDataInfo getStatisticsList(Long id, String promoterId, Integer pageIndex, Integer pageSize, Date startTime, Date endTime, Integer memberType,
                          Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc, String searchValue);

}
