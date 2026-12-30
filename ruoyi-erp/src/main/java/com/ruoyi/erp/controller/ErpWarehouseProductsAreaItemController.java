package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpWarehouseProductsAreaItem;
import com.ruoyi.erp.service.IErpWarehouseProductsAreaItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 【仓库区域】Controller
 *
 * @author ruoyi
 * @date 2022-01-18
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/warehouseProductAreaItem")
public class ErpWarehouseProductsAreaItemController extends BaseController {

    private final IErpWarehouseProductsAreaItemService iErpWarehouseProductsAreaItemService;

    /**
     * 查询【仓库区域】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProductAreaItem:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpWarehouseProductsAreaItem erpWarehouseProductsAreaItem) {
        startPage();
        LambdaQueryWrapper<ErpWarehouseProductsAreaItem> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpWarehouseProductsAreaItem.getName())) {
            lqw.like(ErpWarehouseProductsAreaItem::getName, erpWarehouseProductsAreaItem.getName());
        }
        if (erpWarehouseProductsAreaItem.getParentId() != null) {
            lqw.like(ErpWarehouseProductsAreaItem::getParentId, erpWarehouseProductsAreaItem.getParentId());
        }
        if (erpWarehouseProductsAreaItem.getSort() != null) {
            lqw.like(ErpWarehouseProductsAreaItem::getSort, erpWarehouseProductsAreaItem.getSort());
        }
        List<ErpWarehouseProductsAreaItem> list = iErpWarehouseProductsAreaItemService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出【仓库区域】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProductAreaItem:export')")
    @Log(title = "【导出仓库区域列表】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpWarehouseProductsAreaItem erpWarehouseProductsAreaItem) {
        LambdaQueryWrapper<ErpWarehouseProductsAreaItem> lqw = new LambdaQueryWrapper<>(erpWarehouseProductsAreaItem);
        List<ErpWarehouseProductsAreaItem> list = iErpWarehouseProductsAreaItemService.list(lqw);
        ExcelUtil<ErpWarehouseProductsAreaItem> util = new ExcelUtil<>(ErpWarehouseProductsAreaItem.class);
        return util.exportExcel(list, "item");
    }

    /**
     * 获取【仓库区域】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProductAreaItem:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpWarehouseProductsAreaItemService.getById(id));
    }

    /**
     * 新增【仓库区域】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProductAreaItem:add')")
    @Log(title = "【新增仓库区域】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpWarehouseProductsAreaItem erpWarehouseProductsAreaItem) {
        return toAjax(iErpWarehouseProductsAreaItemService.save(erpWarehouseProductsAreaItem) ? 1 : 0);
    }

    /**
     * 修改【仓库区域】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProductAreaItem:edit')")
    @Log(title = "【修改仓库区域】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpWarehouseProductsAreaItem erpWarehouseProductsAreaItem) {
        return toAjax(iErpWarehouseProductsAreaItemService.updateById(erpWarehouseProductsAreaItem) ? 1 : 0);
    }

    /**
     * 删除【仓库区域】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProductAreaItem:remove')")
    @Log(title = "【删除仓库区域】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpWarehouseProductsAreaItemService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【仓库区域】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseProductAreaItem:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpWarehouseProductsAreaItemService.getById(id));
    }
}
