package com.ruoyi.erp.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.model.domain.ErpFinanceEmail;
import com.ruoyi.erp.mapper.ErpFinanceEmailMapper;
import com.ruoyi.erp.service.IErpFinanceEmailSettingService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * @program: ErpStockInController.java
 * @description:
 * @author: genlin.Li
 * @create: 2023-03-13 17:19
 **/
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class IErpFinanceEmailSettingServiceImpl extends ServiceImpl<ErpFinanceEmailMapper, ErpFinanceEmail> implements IErpFinanceEmailSettingService {

    private final ISysConfigService sysConfigService;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateEmailSetting(Map<String, Object> map) {

        boolean result = false;
        if (map.containsKey("financeEmail")) {
            SysConfig sysConfig = this.sysConfigService.selectSysConfigByKey(SystemConfigConstant.EMAIL_FOR_NOTIFICATION_OF_FINANCE_APPLICATION);
            sysConfig.setConfigValue((String)map.get("financeEmail"));
            result =   this.sysConfigService.updateConfig(sysConfig)>0;
        }
        return result;
    }
}
