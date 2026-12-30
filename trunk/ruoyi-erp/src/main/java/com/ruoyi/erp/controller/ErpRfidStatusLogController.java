package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpRfidStatusLog;
import com.ruoyi.erp.service.IErpRfidStatusLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * erpRfidStatusLogController
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/erpRfidStatusLog")
public class ErpRfidStatusLogController extends BaseController {

    private final IErpRfidStatusLogService iErpRfidStatusLogService;

    /**
     * 查询erpRfidStatusLog列表
     */
    @PreAuthorize("@ss.hasPermi('erp:erpRfidStatusLog:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpRfidStatusLog erpRfidStatusLog) {
        startPage();
        LambdaQueryWrapper<ErpRfidStatusLog> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpRfidStatusLog.getProductName())) {
            lqw.like(ErpRfidStatusLog::getProductName, erpRfidStatusLog.getProductName());
        }
        if (StringUtils.isNotBlank(erpRfidStatusLog.getRfid())) {
            lqw.like(ErpRfidStatusLog::getRfid, erpRfidStatusLog.getRfid());
        }
        if (StringUtils.isNotBlank(erpRfidStatusLog.getWarehouseName())) {
            lqw.like(ErpRfidStatusLog::getWarehouseName, erpRfidStatusLog.getWarehouseName());
        }
        if (erpRfidStatusLog.getProductId() != null) {
            lqw.like(ErpRfidStatusLog::getProductId, erpRfidStatusLog.getProductId());
        }
        if (StringUtils.isNotBlank(erpRfidStatusLog.getProductCode())) {
            lqw.like(ErpRfidStatusLog::getProductCode, erpRfidStatusLog.getProductCode());
        }
        if (StringUtils.isNotBlank(erpRfidStatusLog.getSupplierName())) {
            lqw.like(ErpRfidStatusLog::getSupplierName, erpRfidStatusLog.getSupplierName());
        }
        if (erpRfidStatusLog.getInPrice() != null) {
            lqw.like(ErpRfidStatusLog::getInPrice, erpRfidStatusLog.getInPrice());
        }
        if (erpRfidStatusLog.getStatus() != null) {
            lqw.like(ErpRfidStatusLog::getStatus, erpRfidStatusLog.getStatus());
        }
        if (erpRfidStatusLog.getLiquidationStatus() != null) {
            lqw.like(ErpRfidStatusLog::getLiquidationStatus, erpRfidStatusLog.getLiquidationStatus());
        }
        if (erpRfidStatusLog.getWarehouseProductType() != null) {
            lqw.like(ErpRfidStatusLog::getWarehouseProductType, erpRfidStatusLog.getWarehouseProductType());
        }
        if (StringUtils.isNotBlank(erpRfidStatusLog.getOperate())) {
            lqw.like(ErpRfidStatusLog::getOperate, erpRfidStatusLog.getOperate());
        }
        if (erpRfidStatusLog.getOperateType() != null) {
            lqw.like(ErpRfidStatusLog::getOperateType, erpRfidStatusLog.getOperateType());
        }
        if (StringUtils.isNotBlank(erpRfidStatusLog.getOriginalOrderId())) {
            lqw.like(ErpRfidStatusLog::getOriginalOrderId, erpRfidStatusLog.getOriginalOrderId());
        }
        List<ErpRfidStatusLog> list = iErpRfidStatusLogService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出erpRfidStatusLog列表
     */
    @PreAuthorize("@ss.hasPermi('erp:erpRfidStatusLog:export')")
    @Log(title = "erpRfidStatusLog", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpRfidStatusLog erpRfidStatusLog) {
        LambdaQueryWrapper<ErpRfidStatusLog> lqw = new LambdaQueryWrapper<>(erpRfidStatusLog);
        List<ErpRfidStatusLog> list = iErpRfidStatusLogService.list(lqw);
        ExcelUtil<ErpRfidStatusLog> util = new ExcelUtil<>(ErpRfidStatusLog.class);
        return util.exportExcel(list, "erpRfidStatusLog");
    }

    /**
     * 获取erpRfidStatusLog详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:erpRfidStatusLog:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpRfidStatusLogService.getById(id));
    }

    /**
     * 新增erpRfidStatusLog
     */
    @PreAuthorize("@ss.hasPermi('erp:erpRfidStatusLog:add')")
    @Log(title = "erpRfidStatusLog", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpRfidStatusLog erpRfidStatusLog) {
        return toAjax(iErpRfidStatusLogService.save(erpRfidStatusLog) ? 1 : 0);
    }

    /**
     * 修改erpRfidStatusLog
     */
    @PreAuthorize("@ss.hasPermi('erp:erpRfidStatusLog:edit')")
    @Log(title = "erpRfidStatusLog", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpRfidStatusLog erpRfidStatusLog) {
        return toAjax(iErpRfidStatusLogService.updateById(erpRfidStatusLog) ? 1 : 0);
    }

    /**
     * 删除erpRfidStatusLog
     */
    @PreAuthorize("@ss.hasPermi('erp:erpRfidStatusLog:remove')")
    @Log(title = "erpRfidStatusLog", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpRfidStatusLogService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * erpRfidStatusLog详细
     */
    @PreAuthorize("@ss.hasPermi('erp:erpRfidStatusLog:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpRfidStatusLogService.getById(id));
    }
}
