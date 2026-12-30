package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.smc.model.SmcNoticeModel;
import com.ruoyi.system.domain.SysNotice;

public interface ISmcNoticeService extends IService<SysNotice> {

    TableDataInfo getNoticeList(Integer pageIndex, Integer pageSize);

    SmcNoticeModel getNoticeDetail(Long id);

}
