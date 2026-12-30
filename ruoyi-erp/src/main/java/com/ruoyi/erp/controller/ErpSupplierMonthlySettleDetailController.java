package com.ruoyi.erp.controller;

import cn.afterturn.easypoi.excel.entity.TemplateExportParams;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.excel.ExportExcelForTemplateUtils;
import com.ruoyi.model.domain.ErpSupplier;
import com.ruoyi.model.domain.ErpSupplierMonthlySettle;
import com.ruoyi.model.domain.ErpSupplierMonthlySettleDetail;
import com.ruoyi.model.ErpSupplierMonthlySettleDetailModel;
import com.ruoyi.erp.service.IErpSupplierMonthlySettleDetailService;
import com.ruoyi.erp.service.IErpSupplierMonthlySettleService;
import com.ruoyi.erp.service.IErpSupplierService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 【请填写功能名称】Controller
 *
 * @author ruoyi
 * @date 2021-10-22
 */

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/settle/detail")
public class ErpSupplierMonthlySettleDetailController extends BaseController {
    private final IErpSupplierMonthlySettleDetailService iErpSupplierMonthlySettleDetailService;
    private final IErpSupplierMonthlySettleService supplierMonthlySettleService;
    private final IErpSupplierService supplierService;

    /**
     * 查询【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('supplier:monthly:viewDetail')")
    @GetMapping("/list")
    public TableDataInfo list(ErpSupplierMonthlySettleDetail erpSupplierMonthlySettleDetail) {
        startPage();
        List<ErpSupplierMonthlySettleDetailModel> list = iErpSupplierMonthlySettleDetailService.getModelList(erpSupplierMonthlySettleDetail.getSupplierMonthlySettleId(), null);
        return getDataTable(list);
    }

    /**
     * 导出【供应商月结报表】列表
     */
    @PreAuthorize("@ss.hasPermi('supplier:monthly:export')")
    @Log(title = "【导出供应商月结报表】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpSupplierMonthlySettleDetail erpSupplierMonthlySettleDetail) {
        List<ErpSupplierMonthlySettleDetailModel> list = iErpSupplierMonthlySettleDetailService.getModelList(erpSupplierMonthlySettleDetail.getSupplierMonthlySettleId(), null);
        for (ErpSupplierMonthlySettleDetailModel o : list) {
            if (o.getReceiveTime() != null) {
                o.setReceiveTimeStr(DateFormatUtils.format(o.getReceiveTime(), "yyyy-MM-dd HH:mm:ss"));
            }
            if (StringUtils.isNotBlank(o.getSkuName())) {
                o.setProductName(o.getProductName() + " " + o.getSkuName());
            }
            o.setSaleQuantity(1);
            o.setNullString("");
        }

        ErpSupplierMonthlySettle settle = this.supplierMonthlySettleService.getById(erpSupplierMonthlySettleDetail.getSupplierMonthlySettleId());
        ErpSupplier supplier = this.supplierService.getById(settle.getSupplierId());

        Map<String, Object> map = new HashMap<>(10);
        map.put("settleSn", settle.getSettleSn());
        map.put("dateStrBegin", DateFormatUtils.format(settle.getSettleTimeBegin(), "yyyy-MM-dd"));
        map.put("dateStrEnd", DateFormatUtils.format(settle.getSettleTimeEnd(), "yyyy-MM-dd"));
        map.put("supplierId", supplier.getId());
        map.put("supplierName", supplier.getName());
        map.put("settleAmountTotal", settle.getSettleAmountTotal());
        map.put("modelList", list);

        String filePath;
        if (shopType.equals(Constants.SHOP_TYPE_DOMESTIC)) {
            filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/supplierMonthlySettleTemplate_domestic.xlsx";
        } else {
            filePath = Objects.requireNonNull(getClass().getResource("/")).getPath() + "templates/supplierMonthlySettleTemplate_overseas.xlsx";
        }
        TemplateExportParams templateExportParams = new TemplateExportParams(filePath);
        String sheetName = "供应商月结报表" + UUID.randomUUID() + ".xlsx";
        ExportExcelForTemplateUtils.exportExcel(templateExportParams, map, sheetName);
        return AjaxResult.success(sheetName);
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:detail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierMonthlySettleDetailService.getById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:detail:add')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpSupplierMonthlySettleDetail erpSupplierMonthlySettleDetail) {
        return toAjax(iErpSupplierMonthlySettleDetailService.save(erpSupplierMonthlySettleDetail) ? 1 : 0);
    }

    /**
     * 修改【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:detail:edit')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpSupplierMonthlySettleDetail erpSupplierMonthlySettleDetail) {
        return toAjax(iErpSupplierMonthlySettleDetailService.updateById(erpSupplierMonthlySettleDetail) ? 1 : 0);
    }

    /**
     * 删除【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:detail:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpSupplierMonthlySettleDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【请填写功能名称】详细
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierMonthlySettleDetailService.getById(id));
    }
}
