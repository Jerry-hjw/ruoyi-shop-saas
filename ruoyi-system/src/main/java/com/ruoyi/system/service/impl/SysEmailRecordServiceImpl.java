package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.enums.EmailDetailStatus;
import com.ruoyi.common.enums.EmailStatus;
import com.ruoyi.system.domain.SysEmailDetailRecord;
import com.ruoyi.system.mapper.SysEmailDetailRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.mapper.SysEmailRecordMapper;
import com.ruoyi.system.domain.SysEmailRecord;
import com.ruoyi.system.service.ISysEmailRecordService;

/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-06-23
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class SysEmailRecordServiceImpl extends ServiceImpl<SysEmailRecordMapper, SysEmailRecord> implements ISysEmailRecordService {

    private final SysEmailRecordMapper sysEmailRecordMapper;

    private final SysEmailDetailRecordMapper sysEmailDetailRecordMapper;

    @Override
    public void updateStatusById(Long id) {
        LambdaQueryWrapper<SysEmailDetailRecord> lqy = new LambdaQueryWrapper<SysEmailDetailRecord>();
        lqy.eq(SysEmailDetailRecord :: getEmailRecordId, id);
        // 邮件总数
        int emailCount = this.sysEmailDetailRecordMapper.selectCount(lqy);
        // 统计已成功发送邮件总数
        lqy = new LambdaQueryWrapper<SysEmailDetailRecord>();
        lqy.eq(SysEmailDetailRecord :: getStatus, EmailDetailStatus.SUCCESS.getCode());
        lqy.eq(SysEmailDetailRecord :: getEmailRecordId, id);
        int successEmailCount = this.sysEmailDetailRecordMapper.selectCount(lqy);
        if (successEmailCount == 0) {// 全部未发送
            this.sysEmailRecordMapper.updateStatusById(id, EmailStatus.FAIL.getCode());
        } else if (successEmailCount == emailCount) {// 全部成功发送
            this.sysEmailRecordMapper.updateStatusById(id, EmailStatus.SUCCESS.getCode());
        } else {// 部分发送
            this.sysEmailRecordMapper.updateStatusById(id, EmailStatus.PART_BE_SENDED.getCode());
        }
    }
}
