package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopAllianceRebateMonthlySettle;
import com.ruoyi.smc.mapper.SmcReportMapper;
import com.ruoyi.smc.model.SmcReportDetailModel;
import com.ruoyi.smc.model.SmcReportListModel;
import com.ruoyi.smc.model.SmcReportOrderModel;
import com.ruoyi.smc.service.ISmcReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SmcReportServiceImpl extends ServiceImpl<SmcReportMapper, ShopAllianceRebateMonthlySettle> implements ISmcReportService {

    @Autowired
    private SmcReportMapper reportMapper;

    @Override
    public TableDataInfo getReportList(Long franchiseeId, Integer startTime, Integer endTime, Integer pageIndex, Integer pageSize) {
        return getReport(franchiseeId,startTime, endTime, pageIndex, pageSize);
    }

    @Override
    public SmcReportDetailModel getReportDetail(Long id) {
        return reportMapper.getReportDetail(id);
    }


    @Override
    public TableDataInfo getOrderList(Long id, Integer pageIndex, Integer pageSize) {
        return getOrder(id, pageIndex, pageSize);
    }

//    =====================private=====================================
    private TableDataInfo getReport(Long franchiseeId, Integer startTime, Integer endTime, Integer pageIndex, Integer pageSize) {
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }
        TableDataInfo table = new TableDataInfo();
        List<SmcReportListModel> list = reportMapper.getReportList(franchiseeId, startTime, endTime);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private TableDataInfo getOrder(Long id, Integer pageIndex, Integer pageSize) {
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }
        TableDataInfo table = new TableDataInfo();
        List<SmcReportOrderModel> list = reportMapper.getOrderList(id);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }
}

