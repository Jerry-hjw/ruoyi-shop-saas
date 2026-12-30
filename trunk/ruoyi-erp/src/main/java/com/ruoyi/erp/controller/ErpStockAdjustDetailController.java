package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpStockAdjustDetail;
import com.ruoyi.erp.service.IErpStockAdjustDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 调节单详情Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/adjustDetail")
public class ErpStockAdjustDetailController extends BaseController {

    private final IErpStockAdjustDetailService iErpStockAdjustDetailService;

    /**
     * 查询调节单详情列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpStockAdjustDetail erpStockAdjustDetail) {
        startPage();
        LambdaQueryWrapper<ErpStockAdjustDetail> lqw = new LambdaQueryWrapper<>();
        List<ErpStockAdjustDetail> list = iErpStockAdjustDetailService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出调节单详情列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:export')")
    @Log(title = "调节单详情", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpStockAdjustDetail erpStockAdjustDetail) {
        LambdaQueryWrapper<ErpStockAdjustDetail> lqw = new LambdaQueryWrapper<>(erpStockAdjustDetail);
        List<ErpStockAdjustDetail> list = iErpStockAdjustDetailService.list(lqw);
        ExcelUtil<ErpStockAdjustDetail> util = new ExcelUtil<>(ErpStockAdjustDetail.class);
        return util.exportExcel(list, "detail");
    }

    /**
     * 获取调节单详情详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:detail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockAdjustDetailService.getById(id));
    }

    /**
     * 新增调节单详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:add')")
    @Log(title = "调节单详情", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpStockAdjustDetail erpStockAdjustDetail) {
        return toAjax(iErpStockAdjustDetailService.save(erpStockAdjustDetail) ? 1 : 0);
    }

    /**
     * 修改调节单详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:edit')")
    @Log(title = "调节单详情", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpStockAdjustDetail erpStockAdjustDetail) {
        return toAjax(iErpStockAdjustDetailService.updateById(erpStockAdjustDetail) ? 1 : 0);
    }

    /**
     * 删除调节单详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:remove')")
    @Log(title = "调节单详情", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpStockAdjustDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 调节单详情详细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockAdjustDetailService.getById(id));
    }
}
