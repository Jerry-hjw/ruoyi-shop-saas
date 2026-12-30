package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpCustomer;
import com.ruoyi.erp.service.IErpCustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 【客户】Controller
 *
 * @author ruoyi
 * @date 2021-09-24
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/customer")
public class ErpCustomerController extends BaseController {

    private final IErpCustomerService iErpCustomerService;

    /**
     * 查询【客户】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:customer:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpCustomer erpCustomer) {
        startPage();
        LambdaQueryWrapper<ErpCustomer> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpCustomer.getName())) {
            lqw.like(ErpCustomer::getName, erpCustomer.getName());
        }
        if (StringUtils.isNotBlank(erpCustomer.getPhone())) {
            lqw.like(ErpCustomer::getPhone, erpCustomer.getPhone());
        }
        if (erpCustomer.getStatus() != null) {
            lqw.like(ErpCustomer::getStatus, erpCustomer.getStatus());
        }
        List<ErpCustomer> list = iErpCustomerService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出【客户】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:customer:export')")
    @Log(title = "【导出客户列表】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpCustomer erpCustomer) {
        LambdaQueryWrapper<ErpCustomer> lqw = new LambdaQueryWrapper<>(erpCustomer);
        List<ErpCustomer> list = iErpCustomerService.list(lqw);
        ExcelUtil<ErpCustomer> util = new ExcelUtil<>(ErpCustomer.class);
        return util.exportExcel(list, "customer");
    }

    /**
     * 获取【客户】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:customer:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpCustomerService.getById(id));
    }

    /**
     * 新增【客户】
     */
    @PreAuthorize("@ss.hasPermi('erp:customer:add')")
    @Log(title = "【新增客户】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpCustomer erpCustomer) {
        return toAjax(iErpCustomerService.save(erpCustomer) ? 1 : 0);
    }

    /**
     * 修改【客户】
     */
    @PreAuthorize("@ss.hasPermi('erp:customer:edit')")
    @Log(title = "【修改客户】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpCustomer erpCustomer) {
        return toAjax(iErpCustomerService.updateById(erpCustomer) ? 1 : 0);
    }

    /**
     * 删除【客户】
     */
    @PreAuthorize("@ss.hasPermi('erp:customer:remove')")
    @Log(title = "【删除客户】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpCustomerService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【客户】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:customer:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpCustomerService.getById(id));
    }
}
