package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpUnit;
import com.ruoyi.model.ErpUnitModel;
import com.ruoyi.erp.service.IErpUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 计量单位Controller
 *
 * @author ruoyi
 * @date 2021-04-08
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/unit")
public class ErpUnitController extends BaseController {

    private final IErpUnitService iErpUnitService;

    /**
     * 查询计量单位列表
     */
//    @PreAuthorize("@ss.hasPermi('erp:unit:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpUnitModel erpUnit) throws Exception {
        startPage();
        LambdaQueryWrapper<ErpUnit> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpUnit.getName())) {
            lqw.like(ErpUnit::getName, erpUnit.getName());
        }
        if (StringUtils.isNotBlank(erpUnit.getBasicUnit())) {
            lqw.like(ErpUnit::getBasicUnit, erpUnit.getBasicUnit());
        }
        if (StringUtils.isNotBlank(erpUnit.getOtherUnit())) {
            lqw.like(ErpUnit::getOtherUnit, erpUnit.getOtherUnit());
        }
        if (erpUnit.getRatio() != null) {
            lqw.like(ErpUnit::getRatio, erpUnit.getRatio());
        }
        if (erpUnit.getDeleteStatus() != null) {
            lqw.eq(ErpUnit::getDeleteStatus, erpUnit.getDeleteStatus());
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (StringUtils.isNotBlank(erpUnit.getCreateTimeBegin())) {
            lqw.ge(ErpUnit::getCreateTime, sdf.parse(erpUnit.getCreateTimeBegin() + " 00:00:00"));
        }
        if (StringUtils.isNotBlank(erpUnit.getCreateTimeEnd())) {
            lqw.le(ErpUnit::getCreateTime, sdf.parse(erpUnit.getCreateTimeEnd() + " 23:59:59"));
        }

        //lqw.eq(ErpUnit::getDeleteStatus ,0);
        lqw.orderByDesc(ErpUnit::getCreateTime);
        List<ErpUnit> list = iErpUnitService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出计量单位列表
     */
    @PreAuthorize("@ss.hasPermi('erp:unit:export')")
    @Log(title = "计量单位", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpUnit erpUnit) {
        LambdaQueryWrapper<ErpUnit> lqw = new LambdaQueryWrapper<>(erpUnit);
        List<ErpUnit> list = iErpUnitService.list(lqw);
        ExcelUtil<ErpUnit> util = new ExcelUtil<>(ErpUnit.class);
        return util.exportExcel(list, "unit");
    }

    /**
     * 获取计量单位详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:unit:list')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpUnitService.getById(id));
    }

    /**
     * 新增计量单位
     */
    @PreAuthorize("@ss.hasPermi('erp:unit:add')")
    @Log(title = "计量单位", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpUnit erpUnit) {
        erpUnit.setCreateTime(new Date());
        return toAjax(iErpUnitService.save(erpUnit) ? 1 : 0);
    }

    /**
     * 修改计量单位
     */
    @PreAuthorize("@ss.hasPermi('erp:unit:edit')")
    @Log(title = "计量单位", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpUnit erpUnit) {
        return toAjax(iErpUnitService.updateById(erpUnit) ? 1 : 0);
    }

    /**
     * 删除计量单位
     */
    @PreAuthorize("@ss.hasPermi('erp:unit:remove')")
    @Log(title = "计量单位", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpUnitService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 计量单位详细
     */
    @PreAuthorize("@ss.hasPermi('erp:unit:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpUnitService.getById(id));
    }

    /**
     * 获取当前所有单位
     *
     * @return
     */
    @RequestMapping(value = "/listAllUnit", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult listAllUnit() {
        return AjaxResult.success(iErpUnitService.getAllUnitList());
    }

//    /**
//     * 计量单位详细
//     */
//    @GetMapping(value = "/operate")
//    public AjaxResult operate() {
//        return toAjax(iErpUnitService.doOperate());
//    }
//
//    /**
//     * 计量单位详细
//     */
//    @GetMapping(value = "/test1")
//    public AjaxResult test1() {
//        return toAjax(iErpUnitService.test1());
//    }
//
//    /**
//     * 计量单位详细
//     */
//    @GetMapping(value = "/test2")
//    public AjaxResult test2() {
//        return toAjax(iErpUnitService.test2());
//    }
}
