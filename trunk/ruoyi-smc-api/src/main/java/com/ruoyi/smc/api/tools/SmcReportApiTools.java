package com.ruoyi.smc.api.tools;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.SmcReportDetailModel;
import com.ruoyi.smc.service.ISmcReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SmcReportApiTools extends SmcBaseTools{

    @Autowired
    private ISmcReportService reportService;

    public TableDataInfo getReportList(Integer startTime, Integer endTime, Integer currentPage, Integer pageSize, SmcRealUserModel realUser) throws Exception{
        return reportService.getReportList(realUser.getFranchiseeId(), startTime, endTime, currentPage, pageSize);
    }

    public SmcReportDetailModel getReportDetail(Long id){
        return reportService.getReportDetail(id);
    }


    public TableDataInfo getOrderList(Long id, Integer currentPage, Integer pageSize) throws Exception{
        return reportService.getOrderList(id, currentPage, pageSize);
    }
}
