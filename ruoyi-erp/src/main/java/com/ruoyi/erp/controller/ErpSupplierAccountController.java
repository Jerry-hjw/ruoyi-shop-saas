package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpSupplierAccount;
import com.ruoyi.erp.service.IErpSupplierAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 【供应商账户】Controller
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/supplierAccount")
public class ErpSupplierAccountController extends BaseController {

    private final IErpSupplierAccountService iErpSupplierAccountService;

    /**
     * 查询【供应商账户】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccount:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpSupplierAccount erpSupplierAccount) {
        startPage();
        LambdaQueryWrapper<ErpSupplierAccount> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpSupplierAccount.getName())) {
            lqw.like(ErpSupplierAccount::getName, erpSupplierAccount.getName());
        }
        if (StringUtils.isNotBlank(erpSupplierAccount.getAccountNo())) {
            lqw.like(ErpSupplierAccount::getAccountNo, erpSupplierAccount.getAccountNo());
        }
        if (erpSupplierAccount.getAvailableBalance() != null) {
            lqw.like(ErpSupplierAccount::getAvailableBalance, erpSupplierAccount.getAvailableBalance());
        }
        if (erpSupplierAccount.getSupplierId() != null) {
            lqw.like(ErpSupplierAccount::getSupplierId, erpSupplierAccount.getSupplierId());
        }
        List<ErpSupplierAccount> list = iErpSupplierAccountService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出【供应商账户】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccount:export')")
    @Log(title = "【导出供应商账户】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpSupplierAccount erpSupplierAccount) {
        LambdaQueryWrapper<ErpSupplierAccount> lqw = new LambdaQueryWrapper<>(erpSupplierAccount);
        List<ErpSupplierAccount> list = iErpSupplierAccountService.list(lqw);
        ExcelUtil<ErpSupplierAccount> util = new ExcelUtil<>(ErpSupplierAccount.class);
        return util.exportExcel(list, "account");
    }

    /**
     * 获取【供应商账户】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccount:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierAccountService.getById(id));
    }

    /**
     * 新增【供应商账户】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccount:add')")
    @Log(title = "【新增供应商账户】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpSupplierAccount erpSupplierAccount) {
        return toAjax(iErpSupplierAccountService.save(erpSupplierAccount) ? 1 : 0);
    }

    /**
     * 修改【供应商账户】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccount:edit')")
    @Log(title = "【修改供应商账户】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpSupplierAccount erpSupplierAccount) {
        return toAjax(iErpSupplierAccountService.updateById(erpSupplierAccount) ? 1 : 0);
    }

    /**
     * 删除【供应商账户】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccount:remove')")
    @Log(title = "【删除供应商账户】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpSupplierAccountService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 【供应商账户】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:supplierAccount:detail')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierAccountService.getById(id));
    }
}
