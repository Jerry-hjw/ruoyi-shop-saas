package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpWarehouseSub;
import com.ruoyi.model.ErpWarehouseSubModel;
import com.ruoyi.erp.service.IErpWarehouseSubService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 【子仓库】Controller
 *
 * @author ruoyi
 * @date 2021-12-01
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/warehouseSub")
public class ErpWarehouseSubController extends BaseController {

    private final IErpWarehouseSubService iErpWarehouseSubService;

    /**
     * 查询【子仓库】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseSub:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpWarehouseSub erpWarehouseSub) {
        startPage();
        LambdaQueryWrapper<ErpWarehouseSub> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpWarehouseSub.getName())) {
            lqw.like(ErpWarehouseSub::getName, erpWarehouseSub.getName());
        }
        if (erpWarehouseSub.getWarehouseId() != null) {
            lqw.eq(ErpWarehouseSub::getWarehouseId, erpWarehouseSub.getWarehouseId());
        }
        List<ErpWarehouseSub> list = iErpWarehouseSubService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询【子仓库】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseSub:list')")
    @GetMapping("/selectModelList")
    public TableDataInfo selectModelList(ErpWarehouseSubModel model) {
        startPage();
        List<ErpWarehouseSubModel> list = iErpWarehouseSubService.selectModelList(model);
        return getDataTable(list);
    }

    /**
     * 导出【子仓库】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseSub:export')")
    @Log(title = "【导出子仓库列表】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpWarehouseSub erpWarehouseSub) {
        LambdaQueryWrapper<ErpWarehouseSub> lqw = new LambdaQueryWrapper<>(erpWarehouseSub);
        List<ErpWarehouseSub> list = iErpWarehouseSubService.list(lqw);
        ExcelUtil<ErpWarehouseSub> util = new ExcelUtil<>(ErpWarehouseSub.class);
        return util.exportExcel(list, "sub");
    }

    /**
     * 获取【子仓库】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseSub:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpWarehouseSubService.getById(id));
    }

    /**
     * 新增【子仓库】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseSub:add')")
    @Log(title = "【新增子仓库】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpWarehouseSub erpWarehouseSub) {
        return toAjax(iErpWarehouseSubService.save(erpWarehouseSub) ? 1 : 0);
    }

    /**
     * 修改【子仓库】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseSub:edit')")
    @Log(title = "【修改子仓库】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpWarehouseSub erpWarehouseSub) {
        return toAjax(iErpWarehouseSubService.updateById(erpWarehouseSub) ? 1 : 0);
    }

    /**
     * 删除【子仓库】
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseSub:remove')")
    @Log(title = "【删除子仓库】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpWarehouseSubService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【子仓库】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:warehouseSub:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpWarehouseSubService.getById(id));
    }
}
