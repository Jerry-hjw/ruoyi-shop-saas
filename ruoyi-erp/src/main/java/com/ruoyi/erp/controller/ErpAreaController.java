package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.erp.service.IErpAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商城地区Controller
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/area")
public class ErpAreaController extends BaseController {

    private final IErpAreaService iErpAreaService;

    /**
     * 查询商城地区列表
     */
    @PreAuthorize("@ss.hasPermi('erp:area:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpArea erpArea) {
        startPage();
        LambdaQueryWrapper<ErpArea> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpArea.getName())) {
            lqw.like(ErpArea::getName, erpArea.getName());
        }
        if (erpArea.getParentId() != null) {
            lqw.like(ErpArea::getParentId, erpArea.getParentId());
        }
        if (erpArea.getLevel() != null) {
            lqw.like(ErpArea::getLevel, erpArea.getLevel());
        }
        List<ErpArea> list = iErpAreaService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商城地区列表
     */
    @PreAuthorize("@ss.hasPermi('erp:area:export')")
    @Log(title = "商城地区", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpArea erpArea) {
        LambdaQueryWrapper<ErpArea> lqw = new LambdaQueryWrapper<>(erpArea);
        List<ErpArea> list = iErpAreaService.list(lqw);
        ExcelUtil<ErpArea> util = new ExcelUtil<>(ErpArea.class);
        return util.exportExcel(list, "area");
    }

    /**
     * 获取商城地区详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:area:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpAreaService.getById(id));
    }

    /**
     * 新增商城地区
     */
    @PreAuthorize("@ss.hasPermi('erp:area:add')")
    @Log(title = "商城地区", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpArea erpArea) {
        return toAjax(iErpAreaService.save(erpArea) ? 1 : 0);
    }

    /**
     * 修改商城地区
     */
    @PreAuthorize("@ss.hasPermi('erp:area:edit')")
    @Log(title = "商城地区", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpArea erpArea) {
        return toAjax(iErpAreaService.updateById(erpArea) ? 1 : 0);
    }

    /**
     * 删除商城地区
     */
    @PreAuthorize("@ss.hasPermi('erp:area:remove')")
    @Log(title = "商城地区", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpAreaService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城地区详细
     */
    @PreAuthorize("@ss.hasPermi('erp:area:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpAreaService.getById(id));
    }

    /**
     * 获取当前状态正常的系统用户列表
     *
     * @return
     */
    @RequestMapping(value = "/listProvince", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult listProvince() {
        //level 1 : 省级地区
        return AjaxResult.success(this.iErpAreaService.getAreaListByLevel(1));
    }

    /**
     * 获取当前状态正常的系统用户列表
     *
     * @return
     */
    @PostMapping(value = "/listUnuseArea/{level}/{warehouseType}")
    public AjaxResult listUnuseArea(@PathVariable int level, @PathVariable int warehouseType) {
        //level 1 : 省级地区
        return AjaxResult.success(this.iErpAreaService.listUnuseArea(level, warehouseType));
    }
}
