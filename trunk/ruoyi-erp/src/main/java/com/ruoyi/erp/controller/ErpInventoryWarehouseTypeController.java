package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.sql.SqlUtil;
import com.ruoyi.model.domain.ErpInventoryWarehouseType;
import com.ruoyi.model.InventoryWarehouseTypeProductModel;
import com.ruoyi.erp.service.IErpInventoryWarehouseTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * InventoryWarehouseTypeController
 *
 * @author ruoyi
 * @date 2021-05-07
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/inventoryWarehouseType")
public class ErpInventoryWarehouseTypeController extends BaseController {

    private final IErpInventoryWarehouseTypeService iErpInventoryWarehouseTypeService;

    /**
     * 查询InventoryWarehouseType列表
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryWarehouseType:list')")
    @GetMapping("/list")
    public TableDataInfo list(InventoryWarehouseTypeProductModel queryModel) {

        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        if (StringUtils.isNotNull(pageNum) && StringUtils.isNotNull(pageSize)) {
            String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
            PageHelper.startPage(pageNum, pageSize, orderBy);
        }
        queryModel.setPageNum(pageNum);
        queryModel.setPageSize(pageSize);
        Map<String, Object> respMap = iErpInventoryWarehouseTypeService.findInventoryWarehouseType(queryModel);
        List<InventoryWarehouseTypeProductModel> list = (List<InventoryWarehouseTypeProductModel>) respMap.get("list");
//        int total = (Integer)respMap.get("total");

//        TableDataInfo rspData = new TableDataInfo();
//        rspData.setCode(HttpStatus.SUCCESS);
//        rspData.setMsg("查询成功");
//        rspData.setRows(list);
//        rspData.setTotal(total);

        return getDataTable(list);
    }

    /**
     * 导出InventoryWarehouseType列表
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryWarehouseType:export')")
    @Log(title = "InventoryWarehouseType", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpInventoryWarehouseType erpInventoryWarehouseType) {
        LambdaQueryWrapper<ErpInventoryWarehouseType> lqw = new LambdaQueryWrapper<>(erpInventoryWarehouseType);
        List<ErpInventoryWarehouseType> list = iErpInventoryWarehouseTypeService.list(lqw);
        ExcelUtil<ErpInventoryWarehouseType> util = new ExcelUtil<>(ErpInventoryWarehouseType.class);
        return util.exportExcel(list, "inventoryWarehouseType");
    }

    /**
     * 获取InventoryWarehouseType详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryWarehouseType:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpInventoryWarehouseTypeService.getById(id));
    }

    /**
     * 新增InventoryWarehouseType
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryWarehouseType:add')")
    @Log(title = "InventoryWarehouseType", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpInventoryWarehouseType erpInventoryWarehouseType) {
        return toAjax(iErpInventoryWarehouseTypeService.save(erpInventoryWarehouseType) ? 1 : 0);
    }

    /**
     * 修改InventoryWarehouseType
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryWarehouseType:edit')")
    @Log(title = "InventoryWarehouseType", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpInventoryWarehouseType erpInventoryWarehouseType) {
        return toAjax(iErpInventoryWarehouseTypeService.updateById(erpInventoryWarehouseType) ? 1 : 0);
    }

    /**
     * 删除InventoryWarehouseType
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryWarehouseType:remove')")
    @Log(title = "InventoryWarehouseType", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpInventoryWarehouseTypeService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * InventoryWarehouseType详细
     */
    @PreAuthorize("@ss.hasPermi('erp:inventoryWarehouseType:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpInventoryWarehouseTypeService.getById(id));
    }

    @PostMapping("/findProduct")
    public TableDataInfo findProduct(InventoryWarehouseTypeProductModel queryModel) {

        Map<String, Object> resultMap = iErpInventoryWarehouseTypeService.findInventoryWarehouseTypeProduct(queryModel);
        List<InventoryWarehouseTypeProductModel> list = (List<InventoryWarehouseTypeProductModel>) resultMap.get("list");
        int total = (Integer) resultMap.get("total");
        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setRows(list);
        rspData.setTotal(total);
        return rspData;
    }

}
