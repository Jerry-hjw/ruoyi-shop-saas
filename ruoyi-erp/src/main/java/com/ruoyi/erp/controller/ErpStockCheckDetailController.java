package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpStockCheckDetail;
import com.ruoyi.erp.service.IErpStockCheckDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 盘点单详情Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/checkDetail")
public class ErpStockCheckDetailController extends BaseController {

    private final IErpStockCheckDetailService iErpStockCheckDetailService;

    /**
     * 查询盘点单详情列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpStockCheckDetail erpStockCheckDetail) {
        startPage();
        LambdaQueryWrapper<ErpStockCheckDetail> lqw = new LambdaQueryWrapper<>();
        List<ErpStockCheckDetail> list = iErpStockCheckDetailService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出盘点单详情列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:export')")
    @Log(title = "盘点单详情", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpStockCheckDetail erpStockCheckDetail) {
        LambdaQueryWrapper<ErpStockCheckDetail> lqw = new LambdaQueryWrapper<>(erpStockCheckDetail);
        List<ErpStockCheckDetail> list = iErpStockCheckDetailService.list(lqw);
        ExcelUtil<ErpStockCheckDetail> util = new ExcelUtil<>(ErpStockCheckDetail.class);
        return util.exportExcel(list, "detail");
    }

    /**
     * 获取盘点单详情详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:detail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockCheckDetailService.getById(id));
    }

    /**
     * 新增盘点单详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:add')")
    @Log(title = "盘点单详情", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpStockCheckDetail erpStockCheckDetail) {
        return toAjax(iErpStockCheckDetailService.save(erpStockCheckDetail) ? 1 : 0);
    }

    /**
     * 修改盘点单详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:edit')")
    @Log(title = "盘点单详情", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpStockCheckDetail erpStockCheckDetail) {
        return toAjax(iErpStockCheckDetailService.updateById(erpStockCheckDetail) ? 1 : 0);
    }

    /**
     * 删除盘点单详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:remove')")
    @Log(title = "盘点单详情", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpStockCheckDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 盘点单详情详细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockCheckDetailService.getById(id));
    }
}
