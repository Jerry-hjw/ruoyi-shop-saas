package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.RealTimeDataLog;
import com.ruoyi.shop.mapper.RealTimeDataLogMapper;
import com.ruoyi.shop.service.IReaTimeDataLogService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * RealTimeDataLog业务层处理
 *
 * @author zhengyu
 * @date 2021-11-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class RealTimeDataLogServiceImpl extends ServiceImpl<RealTimeDataLogMapper, RealTimeDataLog> implements IReaTimeDataLogService {

//	private final RealTimeDataLogMapper realTimeDataLogMapper;

    @Override
    public boolean updateRemarkBySessionIdOrderNo(String remark, String sessionId, String orderNo) {
        if (StringUtils.isBlank(remark) || StringUtils.isBlank(sessionId) || StringUtils.isBlank(orderNo)) {
            return false;
        }

        LambdaUpdateWrapper<RealTimeDataLog> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(RealTimeDataLog::getRemark, remark)
                .set(RealTimeDataLog::getUpdateTime, new Date())
                .eq(RealTimeDataLog::getSessionId, sessionId)
                .eq(RealTimeDataLog::getOrderNo, orderNo);

        return update(updateWrapper);

    }

    @Override
    public boolean updateStatusBySessionIdOrderNo(Integer status, String sessionId, String orderNo, String remark) {
        if (status == null || StringUtils.isBlank(sessionId) || StringUtils.isBlank(orderNo)) {
            return false;
        }

        LambdaUpdateWrapper<RealTimeDataLog> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(RealTimeDataLog::getStatus, status)
                .set(RealTimeDataLog::getUpdateTime, new Date())
                .set(RealTimeDataLog::getRemark, remark)
                .eq(RealTimeDataLog::getSessionId, sessionId)
                .eq(RealTimeDataLog::getOrderNo, orderNo);

        return update(updateWrapper);
    }

}
