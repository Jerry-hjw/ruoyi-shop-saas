package com.ruoyi.smc.api.tools;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.smc.model.SmcNoticeModel;
import com.ruoyi.smc.service.ISmcNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SmcNoticeAPiTools extends SmcBaseTools{

    @Autowired
    private ISmcNoticeService noticeService;

    public TableDataInfo getNoticeList(Integer pageIndex, Integer pageSize){
        return noticeService.getNoticeList(pageIndex, pageSize);
    }

    public SmcNoticeModel getNoticeDetail(Long id) {
        return noticeService.getNoticeDetail(id);
    }
}
