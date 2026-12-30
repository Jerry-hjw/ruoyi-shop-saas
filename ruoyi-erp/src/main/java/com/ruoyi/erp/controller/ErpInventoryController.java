package com.ruoyi.erp.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.ErpInventoryModel;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.util.ErpCommonUtil;
import com.ruoyi.framework.web.service.SysPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * 库存Controller
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/inventory")
public class ErpInventoryController extends BaseController {

    private final IErpInventoryService iErpInventoryService;
    //    private final IErpInventoryHistoryService erpInventoryHistoryService;
    private final SysPermissionService sysPermissionService;

    /**
     * 查询库存列表
     */
    @PreAuthorize("@ss.hasPermi('erp:inventory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpInventoryModel queryModel) {
        startPage();
        List<ErpInventoryModel> list = iErpInventoryService.selectList(queryModel);
        return getDataTable(list);
    }

    /**
     * 未销售商品库存
     */
    @PreAuthorize("@ss.hasPermi('erp:unSaleInventory:list')")
    @GetMapping("/unSaleList")
    public TableDataInfo unSaleList(ErpInventoryModel queryModel) {
        startPage();
        List<ErpInventoryModel> list = iErpInventoryService.unSaleList(queryModel);
        return getDataTable(list);
    }

    /**
     * 导出库存列表
     */
    @PreAuthorize("@ss.hasPermi('erp:inventory:export')")
    @Log(title = "库存", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpInventoryModel queryModel, HttpServletRequest request) {

        boolean isShowCostPrice = sysPermissionService.checkPermi("erp:costPrice:view");

        List<ErpInventoryModel> list = iErpInventoryService.selectList(queryModel);


        for (ErpInventoryModel detail : list) {
            if (StringUtils.isNotBlank(detail.getProductSku())) {
                detail.setProductSku(ErpCommonUtil.getSpecStringBySpData(detail.getProductSku()));
            }
            detail.setLastCheckQuantity(detail.getLastCheckQuantity() + detail.getLastCheckLockQuantity() + detail.getLastCheckConstituteQuantity());
            detail.setTotalQuantity(detail.getStockQuantity() + detail.getLockQuantity() + (detail.getConstituteQuantity() == null ? 0 : detail.getConstituteQuantity()));

            if (!isShowCostPrice) {//无权限查看成本价
                detail.setSingleCostPrice(BigDecimal.ZERO);
                detail.setUnitCost(BigDecimal.ZERO);
                detail.setProductPrice(BigDecimal.ZERO);
                detail.setAgentPrice(BigDecimal.ZERO);
                detail.setSecAgentPrice(BigDecimal.ZERO);
                detail.setRegionalAgentPrice(BigDecimal.ZERO);
                detail.setProvincialAgentPrice(BigDecimal.ZERO);
            }
        }
        ExcelUtil<ErpInventoryModel> util = new ExcelUtil<>(ErpInventoryModel.class);
        return util.exportExcel(list, "inventory");
    }

    /**
     * 未销售商品库存 导出库存列表
     */
    @PreAuthorize("@ss.hasPermi('erp:unSaleInventory:export')")
    @Log(title = "库存", businessType = BusinessType.EXPORT)
    @GetMapping("/unSaleExport")
    public AjaxResult unSaleExport(ErpInventoryModel queryModel, HttpServletRequest request) {
        boolean isShowCostPrice = sysPermissionService.checkPermi("erp:unSaleCostPrice:view");
        List<ErpInventoryModel> list = iErpInventoryService.unSaleList(queryModel);
        for (ErpInventoryModel detail : list) {
            if (StringUtils.isNotBlank(detail.getProductSku())) {
                detail.setProductSku(ErpCommonUtil.getSpecStringBySpData(detail.getProductSku()));
            }
            detail.setLastCheckQuantity(detail.getLastCheckQuantity() + detail.getLastCheckLockQuantity() + detail.getLastCheckConstituteQuantity());
            detail.setTotalQuantity(detail.getStockQuantity() + detail.getLockQuantity() + (detail.getConstituteQuantity() == null ? 0 : detail.getConstituteQuantity()));

            if (!isShowCostPrice) {//无权限查看成本价
                detail.setSingleCostPrice(BigDecimal.ZERO);
                detail.setUnitCost(BigDecimal.ZERO);
                detail.setProductPrice(BigDecimal.ZERO);
                detail.setAgentPrice(BigDecimal.ZERO);
                detail.setSecAgentPrice(BigDecimal.ZERO);
                detail.setRegionalAgentPrice(BigDecimal.ZERO);
                detail.setProvincialAgentPrice(BigDecimal.ZERO);
            }
        }
        ExcelUtil<ErpInventoryModel> util = new ExcelUtil<>(ErpInventoryModel.class);
        return util.exportExcel(list, "unSaleInventory");
    }

    /**
     * 获取库存详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:inventory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpInventoryService.getById(id));
    }

    /**
     * 新增库存
     */
    @PreAuthorize("@ss.hasPermi('erp:inventory:add')")
    @Log(title = "库存", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpInventory erpInventory) {
        return toAjax(iErpInventoryService.save(erpInventory) ? 1 : 0);
    }

    /**
     * 修改库存
     */
    @PreAuthorize("@ss.hasPermi('erp:inventory:edit')")
    @Log(title = "库存", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpInventory erpInventory) {
        return toAjax(iErpInventoryService.updateById(erpInventory) ? 1 : 0);
    }

    /**
     * 删除库存
     */
    @PreAuthorize("@ss.hasPermi('erp:inventory:remove')")
    @Log(title = "库存", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpInventoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 库存详细
     */
    @PreAuthorize("@ss.hasPermi('erp:inventory:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpInventoryService.getById(id));
    }

    /**
     * 分配销售库存
     */
//    @Log(title = "分配销售库存" , businessType = BusinessType.UPDATE)
    @PostMapping(value = "/saveSalesInventory")
    public AjaxResult saveSalesInventory(Long id, Integer salesInventory) {
//        ErpInventory inventory = iErpInventoryService.getById(id);
//        if (inventory != null) {
//            if (salesInventory > 0) { //分配销售库存
//                if (inventory.getStockQuantity() < salesInventory) {
//                    return AjaxResult.error("商品编号为：" + inventory.getProductId() + "的可用库存不足, 不能增加");
//                }
//                //减少库存，出库存流水，冻结RFID记录
//                erpInventoryHistoryService.saveAddSalesInventoryHistory(inventory, salesInventory);
//            } else {//回退销售库存到可用
//                if (inventory.getSalesInventory() == null) {
//                    inventory.setSalesInventory(0);
//                }
//                if (inventory.getSalesInventory() < Math.abs(salesInventory)) {
//                    return AjaxResult.error("商品编号为：" + inventory.getProductId() + "的现有销售库存不足, 不能减少");
//                }
//                //回退可用库存，出流水，解冻RFID为待销售
//                erpInventoryHistoryService.saveReduceSalesInventory(inventory, salesInventory);
//            }
//
//        }
        if (salesInventory > 0) {
            //分配销售库存
            //减少库存，出库存流水，冻结RFID记录
            iErpInventoryService.saveAddSalesInventoryHistory(id, salesInventory);
        } else {
            //回退销售库存到可用
            //回退可用库存，出流水，解冻RFID为待销售
            iErpInventoryService.saveReduceSalesInventory(id, salesInventory);
        }
        return AjaxResult.success();
    }
}
