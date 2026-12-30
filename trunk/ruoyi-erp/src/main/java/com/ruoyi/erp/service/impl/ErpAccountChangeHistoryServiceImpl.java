package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.NeedUnFreezeEnum;
import com.ruoyi.common.enums.OriginalOrderTypeEnum;
import com.ruoyi.common.enums.ProjectEnum;
import com.ruoyi.common.enums.SubAccountTypeEnum;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.erp.mapper.ErpAccountChangeHistoryMapper;
import com.ruoyi.model.AllianceProfitDetailModel;
import com.ruoyi.model.DistributorProfitDetailModel;
import com.ruoyi.model.DistributorProfitHistoryModel;
import com.ruoyi.model.ErpAccountChangeHistoryModel;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 账户流水Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-15
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpAccountChangeHistoryServiceImpl extends ServiceImpl<ErpAccountChangeHistoryMapper, ErpAccountChangeHistory> implements IErpAccountChangeHistoryService {

    private final ErpAccountChangeHistoryMapper erpAccountChangeHistoryMapper;

    @Override
    public List<ErpAccountChangeHistory> getErpAccountChangeHistoryList(ErpAccountChangeHistory erpAccountChangeHistory) {
        return erpAccountChangeHistoryMapper.selectErpAccountChangeHistoryList(erpAccountChangeHistory);
    }

    @Override
    public TableDataInfo getMemberProfitHistoryModelList(Long memberId, Integer status, String start, String end, Integer currentPage, Integer pageSize) {
        if (pageSize != null && currentPage != null) {
            PageHelper.startPage(currentPage, pageSize);
        }
        List<DistributorProfitHistoryModel> list = this.erpAccountChangeHistoryMapper.selectMemberProfitHistoryModelList(memberId, status == -1 ? null : status, start, end);
        TableDataInfo rspData = new TableDataInfo();
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public DistributorProfitDetailModel getCommissionDetail(Long id, boolean isWithdraw) {
        if (isWithdraw) {
            return erpAccountChangeHistoryMapper.selectDistributorWithdrawProfitDetailModel(id);
        } else {
            return erpAccountChangeHistoryMapper.selectDistributorProfitDetailModel(id);
        }
    }

    @Override
    public AllianceProfitDetailModel getCommissionAllianceDetail(Long id) {
        return this.erpAccountChangeHistoryMapper.selectAllianceProfitDetailModel(id);
    }

    @Override
    public void updateNotNeedUnfreeze(String originalNo) {
        LambdaQueryWrapper<ErpAccountChangeHistory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpAccountChangeHistory::getProject, ProjectEnum.TRADE_PROFIT.getCode());
        lqw.eq(ErpAccountChangeHistory::getSubAccountType, SubAccountTypeEnum.FROZEN_BALANCE.getCode());
        lqw.eq(ErpAccountChangeHistory::getOriginalOrderType, OriginalOrderTypeEnum.ORDER.getCode());
        lqw.eq(ErpAccountChangeHistory::getOriginalNo, originalNo);
        List<ErpAccountChangeHistory> accountChangeHistoryList = super.list(lqw);
        if (accountChangeHistoryList != null && accountChangeHistoryList.size() > 0) {
            for (ErpAccountChangeHistory accountChangeHistory : accountChangeHistoryList) {
                if (accountChangeHistory != null) {
                    accountChangeHistory.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());
                    super.updateById(accountChangeHistory);
                }
            }
        }
    }

    @Override
    public List<ErpAccountChangeHistoryModel> getErpAccountChangeHistoryModelList(ErpAccountChangeHistory erpAccountChangeHistory) {
        return this.erpAccountChangeHistoryMapper.selectErpAccountChangeHistoryModelList(erpAccountChangeHistory);
    }

    @Override
    public List<ErpAccountChangeHistory> getByNoAndType(String originalNo, Integer type) {
        LambdaQueryWrapper<ErpAccountChangeHistory> lqw = new LambdaQueryWrapper<ErpAccountChangeHistory>()
                .eq(ErpAccountChangeHistory::getOriginalNo, originalNo)
                .eq(ErpAccountChangeHistory::getOriginalOrderType, type);
        return list(lqw);
    }

}
