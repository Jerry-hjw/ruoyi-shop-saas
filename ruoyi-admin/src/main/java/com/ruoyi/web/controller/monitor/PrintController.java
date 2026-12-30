package com.ruoyi.web.controller.monitor;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 打印机监控
 *
 * @author ruoyi
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/monitor/print")
public class PrintController extends BaseController {

    private final ISysConfigService sysConfigService;

    /**
     * 查询总打印机参数
     *
     * @return
     */
    @PreAuthorize("@ss.hasPermi('monitor:print:list')")
    @GetMapping("/list")
    public AjaxResult list() {
        Map<String, Object> map = new HashMap<String, Object>();
        int status = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.TOTAL_PRINTING_STATUS));
        String reason = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.REASON_FOR_PRINTING_PAUSE);
        map.put("status", status);
        map.put("reason", reason);
        return AjaxResult.success(map);
    }

    /**
     * 恢复打印
     */
    @PreAuthorize("@ss.hasPermi('monitor:print:edit')")
    @PutMapping
    public AjaxResult edit(){
        SysConfig sysConfig = sysConfigService.selectSysConfigByKey(SystemConfigConstant.TOTAL_PRINTING_STATUS);
        sysConfig.setConfigValue("1");
        return toAjax(sysConfigService.updateConfig(sysConfig));
    }
}
