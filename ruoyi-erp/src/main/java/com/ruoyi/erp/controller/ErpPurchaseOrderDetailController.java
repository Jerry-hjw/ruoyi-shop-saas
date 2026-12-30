package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpPurchaseOrderDetail;
import com.ruoyi.erp.service.IErpPurchaseOrderDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 【采购单详细】Controller
 *
 * @author ruoyi
 * @date 2021-10-28
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/purchaseOrderDetail")
public class ErpPurchaseOrderDetailController extends BaseController {

    private final IErpPurchaseOrderDetailService iErpPurchaseOrderDetailService;

    /**
     * 查询【采购单详细】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrderDetail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpPurchaseOrderDetail erpPurchaseOrderDetail) {
        startPage();
        LambdaQueryWrapper<ErpPurchaseOrderDetail> lqw = new LambdaQueryWrapper<>();
        List<ErpPurchaseOrderDetail> list = iErpPurchaseOrderDetailService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出【采购单详细】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrderDetail:export')")
    @Log(title = "【导出采购单详细列表】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpPurchaseOrderDetail erpPurchaseOrderDetail) {
        LambdaQueryWrapper<ErpPurchaseOrderDetail> lqw = new LambdaQueryWrapper<>(erpPurchaseOrderDetail);
        List<ErpPurchaseOrderDetail> list = iErpPurchaseOrderDetailService.list(lqw);
        ExcelUtil<ErpPurchaseOrderDetail> util = new ExcelUtil<>(ErpPurchaseOrderDetail.class);
        return util.exportExcel(list, "detail");
    }

    /**
     * 获取【采购单详细】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrderDetail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpPurchaseOrderDetailService.getById(id));
    }

    /**
     * 新增【采购单详细】
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrderDetail:add')")
    @Log(title = "【新采购单详细】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpPurchaseOrderDetail erpPurchaseOrderDetail) {
        return toAjax(iErpPurchaseOrderDetailService.save(erpPurchaseOrderDetail) ? 1 : 0);
    }

    /**
     * 修改【采购单详细】
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrderDetail:edit')")
    @Log(title = "【修改采购单详细】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpPurchaseOrderDetail erpPurchaseOrderDetail) {
        return toAjax(iErpPurchaseOrderDetailService.updateById(erpPurchaseOrderDetail) ? 1 : 0);
    }

    /**
     * 删除【采购单详细】
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrderDetail:remove')")
    @Log(title = "【删除采购单详细】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpPurchaseOrderDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【采购单详细】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:purchaseOrderDetail:details')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpPurchaseOrderDetailService.getById(id));
    }
}
