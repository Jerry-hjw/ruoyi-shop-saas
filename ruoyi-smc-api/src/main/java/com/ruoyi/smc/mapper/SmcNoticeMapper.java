package com.ruoyi.smc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.smc.model.SmcNoticeListModel;
import com.ruoyi.smc.model.SmcNoticeModel;
import com.ruoyi.system.domain.SysNotice;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SmcNoticeMapper extends BaseMapper<SysNotice> {

    List<SmcNoticeListModel> getNoticeList();

    SmcNoticeModel getNoticeDetail(@Param("id") Long id);

}
