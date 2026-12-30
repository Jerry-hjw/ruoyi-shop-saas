package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.RealTimeDataLog;

/**
 * RealTimeDataLog接口
 *
 * @author zhengyu	
 * @date 2021-11-20
 */
public interface IReaTimeDataLogService extends IService<RealTimeDataLog> {

   boolean updateRemarkBySessionIdOrderNo(String remark, String sessionId, String orderNo);
   
   boolean updateStatusBySessionIdOrderNo(Integer status, String sessionId, String orderNo, String remark);
}
