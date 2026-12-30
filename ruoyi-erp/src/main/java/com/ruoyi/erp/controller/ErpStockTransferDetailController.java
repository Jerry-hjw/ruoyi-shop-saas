package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpStockTransferDetail;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.erp.service.IErpStockTransferDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 调拨单详细Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/transferDetail")
public class ErpStockTransferDetailController extends BaseController {

    private final IErpStockTransferDetailService iErpStockTransferDetailService;

    /**
     * 查询调拨单详细列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpStockTransferDetail erpStockTransferDetail) {
        startPage();
        LambdaQueryWrapper<ErpStockTransferDetail> lqw = new LambdaQueryWrapper<>();
        List<ErpStockTransferDetail> list = iErpStockTransferDetailService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出调拨单详细列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:export')")
    @Log(title = "调拨单详细", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpStockTransferDetail erpStockTransferDetail) {
        LambdaQueryWrapper<ErpStockTransferDetail> lqw = new LambdaQueryWrapper<>(erpStockTransferDetail);
        List<ErpStockTransferDetail> list = iErpStockTransferDetailService.list(lqw);
        ExcelUtil<ErpStockTransferDetail> util = new ExcelUtil<>(ErpStockTransferDetail.class);
        return util.exportExcel(list, "detail");
    }

    /**
     * 获取调拨单详细详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:detail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockTransferDetailService.getById(id));
    }

    /**
     * 新增调拨单详细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:add')")
    @Log(title = "调拨单详细", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpStockTransferDetail erpStockTransferDetail) {
        return toAjax(iErpStockTransferDetailService.save(erpStockTransferDetail) ? 1 : 0);
    }

    /**
     * 修改调拨单详细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:edit')")
    @Log(title = "调拨单详细", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpStockTransferDetail erpStockTransferDetail) {
        return toAjax(iErpStockTransferDetailService.updateById(erpStockTransferDetail) ? 1 : 0);
    }

    /**
     * 删除调拨单详细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:remove')")
    @Log(title = "调拨单详细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpStockTransferDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 调拨单详细详细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpStockTransferDetailService.getById(id));
    }

    @GetMapping(value = "/getProductRfidList")
    public TableDataInfo getProductRfidList(ErpRfidForm rfidForm) {
        startPage();
        List<ProductRfidModel> productRfidModelList = iErpStockTransferDetailService.getProductRfidList(rfidForm);
        return getDataTable(productRfidModelList);
    }
}
