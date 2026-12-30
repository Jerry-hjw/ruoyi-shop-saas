package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpCapitalSubLog;
import com.ruoyi.erp.service.IErpCapitalSubLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资金池:子流水Controller
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/capitalSubLog")
public class ErpCapitalSubLogController extends BaseController {

    private final IErpCapitalSubLogService iErpCapitalSubLogService;

    /**
     * 查询资金池:子流水列表
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalLog:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpCapitalSubLog erpCapitalSubLog) {
        startPage();
        List<ErpCapitalSubLog> list = iErpCapitalSubLogService.selectList(erpCapitalSubLog);
        return getDataTable(list);
    }

    /**
     * 导出资金池:子流水列表
     */
    @PreAuthorize("@ss.hasPermi('erp:capitalLog:export')")
    @Log(title = "资金池:子流水", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpCapitalSubLog erpCapitalSubLog) {
        List<ErpCapitalSubLog> list = iErpCapitalSubLogService.selectList(erpCapitalSubLog);
        ExcelUtil<ErpCapitalSubLog> util = new ExcelUtil<>(ErpCapitalSubLog.class);
        return util.exportExcel(list, "log");
    }

   /* *//**
     * 导出资金池:子流水列表
     *//*
    @PreAuthorize("@ss.hasPermi('erp:log:export')")
    @Log(title = "资金池:子流水", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpCapitalSubLog erpCapitalSubLog) {
        LambdaQueryWrapper<ErpCapitalSubLog> lqw = new LambdaQueryWrapper<>(erpCapitalSubLog);
        List<ErpCapitalSubLog> list = iErpCapitalSubLogService.list(lqw);
        ExcelUtil<ErpCapitalSubLog> util = new ExcelUtil<>(ErpCapitalSubLog.class);
        return util.exportExcel(list, "log");
    }

    *//**
     * 获取资金池:子流水详细信息
     *//*
    @PreAuthorize("@ss.hasPermi('erp:log:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpCapitalSubLogService.getById(id));
    }

    *//**
     * 新增资金池:子流水
     *//*
    @PreAuthorize("@ss.hasPermi('erp:log:add')")
    @Log(title = "资金池:子流水", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ErpCapitalSubLog erpCapitalSubLog) {
        return toAjax(iErpCapitalSubLogService.save(erpCapitalSubLog) ? 1 : 0);
    }

    *//**
     * 修改资金池:子流水
     *//*
    @PreAuthorize("@ss.hasPermi('erp:log:edit')")
    @Log(title = "资金池:子流水", businessType = BusinessType.UPDATE)
    @PutMapping("/update")
    public AjaxResult edit(@RequestBody ErpCapitalSubLog erpCapitalSubLog) {
        return toAjax(iErpCapitalSubLogService.updateById(erpCapitalSubLog) ? 1 : 0);
    }

    *//**
     * 删除资金池:子流水
     *//*
    @PreAuthorize("@ss.hasPermi('erp:log:remove')")
    @Log(title = "资金池:子流水", businessType = BusinessType.DELETE)
    @DeleteMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpCapitalSubLogService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    *//**
     * 资金池:子流水详细
     *//*
    @PreAuthorize("@ss.hasPermi('erp:log:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpCapitalSubLogService.getById(id));
    }*/
}
