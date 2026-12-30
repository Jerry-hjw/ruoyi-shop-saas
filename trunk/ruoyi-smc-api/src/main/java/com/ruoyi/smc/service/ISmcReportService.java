package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import com.ruoyi.smc.model.SmcReportDetailModel;

public interface ISmcReportService extends IService<ShopAllianceRebateMonthlySettle> {

    TableDataInfo getReportList(Long franchiseeId, Integer startTime, Integer endTime, Integer pageIndex, Integer pageSize);


    SmcReportDetailModel getReportDetail(Long id);


    TableDataInfo getOrderList(Long id, Integer pageIndex, Integer pageSize);

}
