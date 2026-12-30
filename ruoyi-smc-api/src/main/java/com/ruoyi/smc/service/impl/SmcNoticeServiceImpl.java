package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.smc.mapper.SmcNoticeMapper;
import com.ruoyi.smc.model.SmcNoticeListModel;
import com.ruoyi.smc.model.SmcNoticeModel;
import com.ruoyi.smc.model.SmcProductListModel;
import com.ruoyi.smc.service.ISmcNoticeService;
import com.ruoyi.system.domain.SysNotice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SmcNoticeServiceImpl extends ServiceImpl<SmcNoticeMapper, SysNotice> implements ISmcNoticeService {

    @Autowired
    private SmcNoticeMapper noticeMapper;

    @Override
    public TableDataInfo getNoticeList(Integer pageIndex, Integer pageSize) {
        return getList(pageIndex, pageSize);
    }

    @Override
    public SmcNoticeModel getNoticeDetail(Long id) {
        return noticeMapper.getNoticeDetail(id);
    }


    //===========================private=========================
    private TableDataInfo getList(Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }
        TableDataInfo table = new TableDataInfo();
        List<SmcNoticeListModel> list = noticeMapper.getNoticeList();
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

}
