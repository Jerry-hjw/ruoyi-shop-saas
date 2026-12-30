package com.ruoyi.erp.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpInventoryHistory;
import com.ruoyi.model.ErpInventoryHistoryModel;
import com.ruoyi.erp.service.IErpInventoryHistoryService;
import com.ruoyi.framework.web.service.SysPermissionService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * 库存历史（流水）Controller
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/inventoryHistory")
public class ErpInventoryHistoryController extends BaseController {

    private final IErpInventoryHistoryService iErpInventoryHistoryService;
    private final SysPermissionService sysPermissionService;

    /**
     * 查询库存历史（流水）列表
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpInventoryHistoryModel erpInventoryHistoryModel) {
        startPage();
        List<ErpInventoryHistoryModel> list = iErpInventoryHistoryService.selectList(erpInventoryHistoryModel);
        return getDataTable(list);
    }

    /**
     * 导出库存历史（流水）列表
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:export')")
    @Log(title = "库存历史（流水）", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpInventoryHistoryModel erpInventoryHistory) {

        boolean isShowCostPrice = sysPermissionService.checkPermi("erp:costPrice:view");

        List<ErpInventoryHistoryModel> list = iErpInventoryHistoryService.selectList(erpInventoryHistory);
        ExcelUtil<ErpInventoryHistoryModel> util = new ExcelUtil<>(ErpInventoryHistoryModel.class);

        List<JSONObject> jsonArr;
        StringBuilder sku;
        for (ErpInventoryHistoryModel model : list) {
            if (StringUtils.isNotBlank(model.getProductSku())) {
                jsonArr = JSONArray.parseArray(model.getProductSku(), JSONObject.class);
                sku = new StringBuilder();
                String strSKU;
                for (JSONObject obj : jsonArr) {
                    strSKU = obj.getString("key") + ": " + obj.getString("value") + "  ";
                    sku.append(strSKU);
                }
                model.setProductSku(sku.toString());
            }

            if (model.getBeforeQuantity() != null && model.getAfterQuantity() != null) {
                if (model.getBeforeQuantity() < model.getAfterQuantity()) {
                    model.setChangeQuantityStr("+ " + model.getChangeQuantity());
                } else if (model.getBeforeQuantity() > model.getAfterQuantity()
                        && model.getChangeQuantity() > 0) {
                    model.setChangeQuantityStr("- " + model.getChangeQuantity());
                } else {
                    model.setChangeQuantityStr(String.valueOf(model.getChangeQuantity()));
                }
            }

            if (model.getLockBeforeQuantity() != null && model.getLockAfterQuantity() != null) {
                if (model.getLockBeforeQuantity() < model.getLockAfterQuantity()) {
                    model.setLockChangeQuantityStr("+ " + model.getLockChangeQuantity());
                } else if (model.getLockBeforeQuantity() > model.getLockAfterQuantity()
                        && model.getLockChangeQuantity() > 0) {
                    model.setLockChangeQuantityStr("- " + model.getLockChangeQuantity());
                } else {
                    model.setLockChangeQuantityStr(String.valueOf(model.getLockChangeQuantity()));
                }
            }

            if (!isShowCostPrice) {
                model.setUnitCost(BigDecimal.ZERO);
                model.setInPrice(BigDecimal.ZERO);
                model.setSingleCostPrice(BigDecimal.ZERO);
            }
        }
        return util.exportExcel(list, "history");
    }

    /**
     * 获取库存历史（流水）详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpInventoryHistoryService.getById(id));
    }

    /**
     * 新增库存历史（流水）
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:add')")
    @Log(title = "库存历史（流水）", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpInventoryHistory erpInventoryHistory) {
        return toAjax(iErpInventoryHistoryService.save(erpInventoryHistory) ? 1 : 0);
    }

    /**
     * 修改库存历史（流水）
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:edit')")
    @Log(title = "库存历史（流水）", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpInventoryHistory erpInventoryHistory) {
        return toAjax(iErpInventoryHistoryService.updateById(erpInventoryHistory) ? 1 : 0);
    }

    /**
     * 删除库存历史（流水）
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:remove')")
    @Log(title = "库存历史（流水）", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpInventoryHistoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 库存历史（流水）详细
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpInventoryHistoryService.getById(id));
    }
}
