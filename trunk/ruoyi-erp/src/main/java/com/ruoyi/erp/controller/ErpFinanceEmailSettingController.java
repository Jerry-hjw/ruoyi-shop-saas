package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.erp.service.IErpFinanceEmailSettingService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: genlin.Li
 * @create: 2023-03-13 17:05
 **/
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/emailSetting")
public class ErpFinanceEmailSettingController extends BaseController {

    private final ISysConfigService sysConfigService;

    private final IErpFinanceEmailSettingService erpFinanceEmailSettingService;

    //@PreAuthorize("@ss.hasPermi('erp:emailSetting:list')")
    @GetMapping("/list")
    public AjaxResult list() {
        Map<String, String> map = new HashMap<>(1);
        String financeEmail = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.EMAIL_FOR_NOTIFICATION_OF_FINANCE_APPLICATION);
        map.put("financeEmail", financeEmail);
        return AjaxResult.success(map);

    }

    //@PreAuthorize("@ss.hasPermi('erp:emailSetting:edit')")
    @Log(title = "财务邮箱设置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Map<String, Object> map) {
        return toAjax(erpFinanceEmailSettingService.updateEmailSetting(map));

    }



    }
