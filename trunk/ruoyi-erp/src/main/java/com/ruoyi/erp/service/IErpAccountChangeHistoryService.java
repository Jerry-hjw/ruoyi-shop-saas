package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.model.AllianceProfitDetailModel;
import com.ruoyi.model.DistributorProfitDetailModel;
import com.ruoyi.model.ErpAccountChangeHistoryModel;

import java.util.List;

/**
 * 账户流水Service接口
 *
 * @author ruoyi
 * @date 2021-04-15
 */
public interface IErpAccountChangeHistoryService extends IService<ErpAccountChangeHistory> {

    List<ErpAccountChangeHistory> getErpAccountChangeHistoryList(ErpAccountChangeHistory erpAccountChangeHistory);

    TableDataInfo getMemberProfitHistoryModelList(Long memberId, Integer status, String start, String end, Integer currentPage, Integer pageSize);

    DistributorProfitDetailModel getCommissionDetail(Long id, boolean isWithdraw);

    AllianceProfitDetailModel getCommissionAllianceDetail(Long id);

    void updateNotNeedUnfreeze(String originalNo);

    List<ErpAccountChangeHistoryModel> getErpAccountChangeHistoryModelList(ErpAccountChangeHistory erpAccountChangeHistory);

    List<ErpAccountChangeHistory> getByNoAndType(String originalNo, Integer type);


}
