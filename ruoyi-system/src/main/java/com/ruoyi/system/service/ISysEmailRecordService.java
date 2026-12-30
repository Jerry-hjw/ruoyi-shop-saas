package com.ruoyi.system.service;

import com.ruoyi.system.domain.SysEmailRecord;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-06-23
 */
public interface ISysEmailRecordService extends IService<SysEmailRecord> {

    void updateStatusById(Long id);
}
