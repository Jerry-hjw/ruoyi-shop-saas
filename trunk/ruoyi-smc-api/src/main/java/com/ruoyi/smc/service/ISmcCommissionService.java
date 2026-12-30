package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.smc.model.SmcCommissionModel;


public interface ISmcCommissionService extends IService<ErpAccountChangeHistory> {

    SmcCommissionModel getCommission(Long memberId);

    TableDataInfo getList(Integer status, String startTime, String endTime, Long memberId, Integer currentPage, Integer pageSize);


    TableDataInfo getWithdrawList(Integer status, String startTime, String endTime, Long memberId, Integer currentPage, Integer pageSize);

}
