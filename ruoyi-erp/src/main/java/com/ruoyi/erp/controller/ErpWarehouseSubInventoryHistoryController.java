package com.ruoyi.erp.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.ErpSubInventoryHistoryModel;
import com.ruoyi.erp.service.IErpSubInventoryHistoryService;
import com.ruoyi.framework.web.service.SysPermissionService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * 子仓库  库存历史（流水）Controller
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/subInventoryHistory")
public class ErpWarehouseSubInventoryHistoryController extends BaseController {

    private final IErpSubInventoryHistoryService iErpSubInventoryHistoryService;
    private final SysPermissionService sysPermissionService;

    /**
     * 查询库存历史（流水）列表
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpSubInventoryHistoryModel erpInventoryHistoryModel) {
        startPage();
        List<ErpSubInventoryHistoryModel> list = iErpSubInventoryHistoryService.selectList(erpInventoryHistoryModel);
        return getDataTable(list);
    }

    /**
     * 导出库存历史（流水）列表
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:export')")
    @Log(title = "库存历史（流水）", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpSubInventoryHistoryModel erpInventoryHistory) {

        boolean isShowCostPrice = sysPermissionService.checkPermi("erp:costPrice:view");

        List<ErpSubInventoryHistoryModel> list = iErpSubInventoryHistoryService.selectList(erpInventoryHistory);
        ExcelUtil<ErpSubInventoryHistoryModel> util = new ExcelUtil<>(ErpSubInventoryHistoryModel.class);

        List<JSONObject> jsonArr;
        StringBuilder sku;
        for (ErpSubInventoryHistoryModel model : list) {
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
        return util.exportExcel(list, "subHistory");
    }

    /**
     * 获取库存历史（流水）详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryHistory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSubInventoryHistoryService.getById(id));
    }


}
