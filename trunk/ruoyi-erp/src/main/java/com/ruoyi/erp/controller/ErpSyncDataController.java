package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Arrays;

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
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 多平台数据同步Controller
 *
 * @author ruoyi
 * @date 2023-04-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/syncData" )
public class ErpSyncDataController extends BaseController {

    private final IErpSyncDataService iErpSyncDataService;

    /**
     * 查询多平台数据同步列表
     */
    //@PreAuthorize("@ss.hasPermi('erp:syncData:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpSyncData erpSyncData)
    {
        startPage();
        LambdaQueryWrapper<ErpSyncData> lqw = new LambdaQueryWrapper<ErpSyncData>();
        List<ErpSyncData> list = iErpSyncDataService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出多平台数据同步列表
     */
    //@PreAuthorize("@ss.hasPermi('erp:syncData:export')" )
    @Log(title = "多平台数据同步" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ErpSyncData erpSyncData) {
        LambdaQueryWrapper<ErpSyncData> lqw = new LambdaQueryWrapper<ErpSyncData>(erpSyncData);
        List<ErpSyncData> list = iErpSyncDataService.list(lqw);
        ExcelUtil<ErpSyncData> util = new ExcelUtil<ErpSyncData>(ErpSyncData. class);
        return util.exportExcel(list, "syncData" );
    }

    /**
     * 获取多平台数据同步详细信息
     */
    //@PreAuthorize("@ss.hasPermi('erp:syncData:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpSyncDataService.getById(id));
    }

    /**
     * 新增多平台数据同步
     */
    //@PreAuthorize("@ss.hasPermi('erp:syncData:add')" )
    @Log(title = "多平台数据同步" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpSyncData erpSyncData) {
        return toAjax(iErpSyncDataService.save(erpSyncData) ? 1 : 0);
    }

    /**
     * 修改多平台数据同步
     */
    //@PreAuthorize("@ss.hasPermi('erp:syncData:edit')" )
    @Log(title = "多平台数据同步" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpSyncData erpSyncData) {
        return toAjax(iErpSyncDataService.updateById(erpSyncData) ? 1 : 0);
    }

    /**
     * 删除多平台数据同步
     */
    //@PreAuthorize("@ss.hasPermi('erp:syncData:remove')" )
    @Log(title = "多平台数据同步" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpSyncDataService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 多平台数据同步详细
     */
    //@PreAuthorize("@ss.hasPermi('erp:syncData:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iErpSyncDataService.getById(id));
    }
}
