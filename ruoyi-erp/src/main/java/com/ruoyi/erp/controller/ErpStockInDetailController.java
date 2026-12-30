package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpStockInDetail;
import com.ruoyi.erp.service.IErpStockInDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 进仓单明细Controller
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/detail")
public class ErpStockInDetailController extends BaseController {

    private final IErpStockInDetailService iErpStockInDetailService;

    /**
     * 查询进仓单明细列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpStockInDetail erpStockInDetail) {
        startPage();
        LambdaQueryWrapper<ErpStockInDetail> lqw = new LambdaQueryWrapper<>();
        List<ErpStockInDetail> list = iErpStockInDetailService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出进仓单明细列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:export')")
    @Log(title = "进仓单明细", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpStockInDetail erpStockInDetail) {
        LambdaQueryWrapper<ErpStockInDetail> lqw = new LambdaQueryWrapper<>(erpStockInDetail);
        List<ErpStockInDetail> list = iErpStockInDetailService.list(lqw);
        ExcelUtil<ErpStockInDetail> util = new ExcelUtil<>(ErpStockInDetail.class);
        return util.exportExcel(list, "detail");
    }

    /**
     * 获取进仓单明细详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:detail:query')")
    @GetMapping(value = "/{stockInId}")
    public AjaxResult getInfo(@PathVariable("stockInId") Long stockInId) {
        return AjaxResult.success(iErpStockInDetailService.getById(stockInId));
    }

    /**
     * 新增进仓单明细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:add')")
    @Log(title = "进仓单明细", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpStockInDetail erpStockInDetail) {
        return toAjax(iErpStockInDetailService.save(erpStockInDetail) ? 1 : 0);
    }

    /**
     * 修改进仓单明细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:edit')")
    @Log(title = "进仓单明细", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpStockInDetail erpStockInDetail) {
        return toAjax(iErpStockInDetailService.updateById(erpStockInDetail) ? 1 : 0);
    }

    /**
     * 删除进仓单明细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:remove')")
    @Log(title = "进仓单明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{stockInIds}")
    public AjaxResult remove(@PathVariable Long[] stockInIds) {
        return toAjax(iErpStockInDetailService.removeByIds(Arrays.asList(stockInIds)) ? 1 : 0);
    }

    /**
     * 进仓单明细详细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping(value = "/details/{stockInId}")
    public AjaxResult details(@PathVariable("stockInId") Long stockInId) {
        return AjaxResult.success(iErpStockInDetailService.getById(stockInId));
    }
}
