package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpSupplierAccountChangeHistory;
import com.ruoyi.model.ErpSupplierAccountChangeHistoryModel;
import com.ruoyi.erp.service.IErpSupplierAccountChangeHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 【供应商账户流水】Controller
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/supplierAccountChangeHistory")
public class ErpSupplierAccountChangeHistoryController extends BaseController {

    private final IErpSupplierAccountChangeHistoryService iErpSupplierAccountChangeHistoryService;

    /**
     * 查询【供应商账户流水】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccountChangeHistory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpSupplierAccountChangeHistoryModel supplierAccountChangeHistoryModel) {
        startPage();
        List<ErpSupplierAccountChangeHistoryModel> list = iErpSupplierAccountChangeHistoryService.getSupplierAccountChangeHistoryList(supplierAccountChangeHistoryModel);
        return getDataTable(list);
    }

    /**
     * 导出【供应商账户流水】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccountChangeHistory:export')")
    @Log(title = "【导出供应商账户流水】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpSupplierAccountChangeHistoryModel supplierAccountChangeHistoryModel) {
        List<ErpSupplierAccountChangeHistoryModel> list = iErpSupplierAccountChangeHistoryService.getSupplierAccountChangeHistoryList(supplierAccountChangeHistoryModel);
        ExcelUtil<ErpSupplierAccountChangeHistoryModel> util = new ExcelUtil<>(ErpSupplierAccountChangeHistoryModel.class);
        return util.exportExcel(list, "history");
    }

    /**
     * 获取【供应商账户流水】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccountChangeHistory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierAccountChangeHistoryService.getById(id));
    }

    /**
     * 新增【供应商账户流水】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccountChangeHistory:add')")
    @Log(title = "【新增供应商账户流水】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpSupplierAccountChangeHistory erpSupplierAccountChangeHistory) {
        return toAjax(iErpSupplierAccountChangeHistoryService.save(erpSupplierAccountChangeHistory) ? 1 : 0);
    }

    /**
     * 修改【供应商账户流水】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccountChangeHistory:edit')")
    @Log(title = "【修改供应商账户流水】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpSupplierAccountChangeHistory erpSupplierAccountChangeHistory) {
        return toAjax(iErpSupplierAccountChangeHistoryService.updateById(erpSupplierAccountChangeHistory) ? 1 : 0);
    }

    /**
     * 删除【供应商账户流水】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccountChangeHistory:remove')")
    @Log(title = "【删除供应商账户流水】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpSupplierAccountChangeHistoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【供应商账户流水】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccountChangeHistory:detail')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierAccountChangeHistoryService.getById(id));
    }
}
