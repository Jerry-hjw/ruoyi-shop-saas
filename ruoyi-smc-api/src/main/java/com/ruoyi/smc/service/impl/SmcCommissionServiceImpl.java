package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.smc.mapper.SmcCommissionMapper;
import com.ruoyi.smc.model.SmcCommissionListModel;
import com.ruoyi.smc.model.SmcCommissionModel;
import com.ruoyi.smc.model.SmcWithdrawListModel;
import com.ruoyi.smc.service.ISmcCommissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SmcCommissionServiceImpl extends ServiceImpl<SmcCommissionMapper, ErpAccountChangeHistory> implements ISmcCommissionService {

    @Autowired
    private SmcCommissionMapper commissionMapper;

    @Override
    public SmcCommissionModel getCommission(Long memberId) {
        return commissionMapper.getCommission(memberId);
    }

    @Override
    public TableDataInfo getList(Integer status, String startTime, String endTime, Long memberId, Integer currentPage, Integer pageSize) {
        return getCommissionList(status, startTime, endTime, memberId, currentPage, pageSize);
    }

    @Override
    public TableDataInfo getWithdrawList(Integer status, String startTime, String endTime, Long memberId, Integer currentPage, Integer pageSize) {
        return getWithdraw(status,startTime, endTime, memberId, currentPage, pageSize);
    }

    //==============================private================================
    private TableDataInfo getCommissionList(Integer status, String startTime, String endTime, Long memberId, Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }
        TableDataInfo table = new TableDataInfo();
        List<SmcCommissionListModel> list = commissionMapper.getList(status, startTime, endTime, memberId);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private TableDataInfo getWithdraw(Integer status, String startTime, String endTime, Long memberId, Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }
        TableDataInfo table = new TableDataInfo();
        List<SmcWithdrawListModel> list = commissionMapper.getWithdrawList(status, startTime, endTime, memberId);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }
}
