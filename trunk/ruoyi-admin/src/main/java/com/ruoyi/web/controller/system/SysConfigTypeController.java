package com.ruoyi.web.controller.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Arrays;

import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopOrder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.SysConfigType;
import com.ruoyi.system.service.ISysConfigTypeService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 参数配置Controller
 * 
 * @author ruoyi
 * @date 2020-08-03
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/configType" )
public class SysConfigTypeController extends BaseController {

    private final ISysConfigTypeService iSysConfigTypeService;

    /**
     * 查询参数配置列表
     */
    @PreAuthorize("@ss.hasPermi('system:configType:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysConfigType sysConfigType,Date beginDate ,Date endDate)
    {
        startPage();
        LambdaQueryWrapper<SysConfigType> lqw = new LambdaQueryWrapper<SysConfigType>();
        if (StringUtils.isNotBlank(sysConfigType.getConfigName())){
            lqw.like(SysConfigType::getConfigName ,sysConfigType.getConfigName());
        }
        if (StringUtils.isNotBlank(sysConfigType.getConfigKey())){
            lqw.like(SysConfigType::getConfigKey ,sysConfigType.getConfigKey());
        }
        if (StringUtils.isNotNull(beginDate)){
            lqw.ge(SysConfigType::getCreateTime , DateUtils.ceiling(beginDate, Calendar.DATE));
        }
        if (StringUtils.isNotNull(endDate)){
            lqw.lt(SysConfigType::getCreateTime , DateUtils.ceiling(endDate, Calendar.DATE));
        }
        List<SysConfigType> list = iSysConfigTypeService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出参数配置列表
     */
    @PreAuthorize("@ss.hasPermi('system:configType:export')" )
    @GetMapping("/export" )
    public AjaxResult export(SysConfigType sysConfigType) {
        LambdaQueryWrapper<SysConfigType> lqw = new LambdaQueryWrapper<SysConfigType>(sysConfigType);
        List<SysConfigType> list = iSysConfigTypeService.list(lqw);
        ExcelUtil<SysConfigType> util = new ExcelUtil<SysConfigType>(SysConfigType. class);
        return util.exportExcel(list, "configType" );
    }

    /**
     * 获取参数配置详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:configType:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Integer id) {
        return AjaxResult.success(iSysConfigTypeService.getById(id));
    }

    /**
     * 新增参数配置
     */
    @PreAuthorize("@ss.hasPermi('system:configType:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody SysConfigType sysConfigType) {
        if (UserConstants.NOT_UNIQUE.equals(iSysConfigTypeService.checkConfigKeyUnique(sysConfigType)))
        {
            return AjaxResult.error("新增参数'" + sysConfigType.getConfigName() + "'失败，参数键名已存在");
        }
        sysConfigType.setCreateBy(SecurityUtils.getUsername());
        sysConfigType.setCreateTime(new Date());
        System.out.println("123213");
        return toAjax(iSysConfigTypeService.save(sysConfigType) ? 1 : 0);
    }

    /**
     * 修改参数配置
     */
    @PreAuthorize("@ss.hasPermi('system:configType:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody SysConfigType sysConfigType) {
        sysConfigType.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(iSysConfigTypeService.updateById(sysConfigType) ? 1 : 0);
    }

    /**
     * 刪除参数配置
     */
    @PreAuthorize("@ss.hasPermi('system:configType:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Integer[] ids) {
        return toAjax(iSysConfigTypeService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }
}
