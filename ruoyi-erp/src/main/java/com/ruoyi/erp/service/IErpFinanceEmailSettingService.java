package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpFinanceEmail;

import java.util.Map;

/**
 * @author: genlin.Li
 * @create: 2023-03-13 17:12
 **/
public interface IErpFinanceEmailSettingService extends IService<ErpFinanceEmail> {

    boolean updateEmailSetting(Map<String, Object> map);

}
