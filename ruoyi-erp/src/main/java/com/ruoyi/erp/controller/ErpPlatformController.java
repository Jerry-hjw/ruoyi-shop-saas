package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Arrays;

import com.ruoyi.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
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
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 平台Controller
 *
 * @author ruoyi
 * @date 2023-04-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/platform" )
public class ErpPlatformController extends BaseController {

    private final IErpPlatformService iErpPlatformService;

    /**
     * 查询平台列表
     */
//    @PreAuthorize("@ss.hasPermi('erp:platform:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpPlatform erpPlatform)
    {
        startPage();
        LambdaQueryWrapper<ErpPlatform> lqw = new LambdaQueryWrapper<ErpPlatform>();
        if (StringUtils.isNotBlank(erpPlatform.getPlatformName())){
            lqw.like(ErpPlatform::getPlatformName ,erpPlatform.getPlatformName());
        }
        if (StringUtils.isNotBlank(erpPlatform.getAbbreviation())){
            lqw.like(ErpPlatform::getAbbreviation ,erpPlatform.getAbbreviation());
        }
        if (StringUtils.isNotBlank(erpPlatform.getApiUrl())){
            lqw.like(ErpPlatform::getApiUrl ,erpPlatform.getApiUrl());
        }
        if (StringUtils.isNotBlank(erpPlatform.getApiKey())){
            lqw.like(ErpPlatform::getApiKey ,erpPlatform.getApiKey());
        }
        if (StringUtils.isNotBlank(erpPlatform.getWebsiteUrl())){
            lqw.like(ErpPlatform::getWebsiteUrl ,erpPlatform.getWebsiteUrl());
        }
        if (StringUtils.isNotBlank(erpPlatform.getAddress())){
            lqw.like(ErpPlatform::getAddress ,erpPlatform.getAddress());
        }
        if (StringUtils.isNotBlank(erpPlatform.getContactsName())){
            lqw.like(ErpPlatform::getContactsName ,erpPlatform.getContactsName());
        }
        if (StringUtils.isNotBlank(erpPlatform.getContactsTel())){
            lqw.like(ErpPlatform::getContactsTel ,erpPlatform.getContactsTel());
        }
        if (StringUtils.isNotBlank(erpPlatform.getEmail())){
            lqw.like(ErpPlatform::getEmail ,erpPlatform.getEmail());
        }
        if (erpPlatform.getDefaultWarehouseId() != null){
            lqw.like(ErpPlatform::getDefaultWarehouseId ,erpPlatform.getDefaultWarehouseId());
        }
        if (StringUtils.isNotBlank(erpPlatform.getCurrency())){
            lqw.like(ErpPlatform::getCurrency ,erpPlatform.getCurrency());
        }
        List<ErpPlatform> list = iErpPlatformService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出平台列表
     */
//    @PreAuthorize("@ss.hasPermi('erp:platform:export')" )
    @Log(title = "平台" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ErpPlatform erpPlatform) {
        LambdaQueryWrapper<ErpPlatform> lqw = new LambdaQueryWrapper<ErpPlatform>(erpPlatform);
        List<ErpPlatform> list = iErpPlatformService.list(lqw);
        ExcelUtil<ErpPlatform> util = new ExcelUtil<ErpPlatform>(ErpPlatform. class);
        return util.exportExcel(list, "platform" );
    }

    /**
     * 获取平台详细信息
     */
//    @PreAuthorize("@ss.hasPermi('erp:platform:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpPlatformService.getById(id));
    }

    /**
     * 新增平台
     */
//    @PreAuthorize("@ss.hasPermi('erp:platform:add')" )
    @Log(title = "平台" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpPlatform erpPlatform) {
        return toAjax(iErpPlatformService.save(erpPlatform) ? 1 : 0);
    }

    /**
     * 修改平台
     */
//    @PreAuthorize("@ss.hasPermi('erp:platform:edit')" )
    @Log(title = "平台" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpPlatform erpPlatform) {
        return toAjax(iErpPlatformService.updateById(erpPlatform) ? 1 : 0);
    }

    /**
     * 删除平台
     */
//    @PreAuthorize("@ss.hasPermi('erp:platform:remove')" )
    @Log(title = "平台" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpPlatformService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 平台详细
     */
//    @PreAuthorize("@ss.hasPermi('erp:platform:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpPlatformService.getById(id));
    }
}
