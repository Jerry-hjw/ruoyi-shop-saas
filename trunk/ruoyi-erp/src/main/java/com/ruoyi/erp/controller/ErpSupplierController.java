package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpSupplier;
import com.ruoyi.model.domain.ErpSupplierAccount;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.service.IErpSupplierAccountService;
import com.ruoyi.erp.service.IErpSupplierService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 【供应商】Controller
 *
 * @author ruoyi
 * @date 2021-09-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/supplier")
public class ErpSupplierController extends BaseController {

    private final IErpSupplierService iErpSupplierService;
    private final IErpSupplierAccountService erpSupplierAccountService;
    private final IErpWarehouseProductsService erpWarehouseProductsService;

    /**
     * 查询【供应商】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:supplier:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpSupplier erpSupplier) {
        startPage();
        LambdaQueryWrapper<ErpSupplier> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpSupplier.getCode())) {
            lqw.eq(ErpSupplier::getCode, erpSupplier.getCode());
        }
        if (StringUtils.isNotBlank(erpSupplier.getName())) {
            lqw.like(ErpSupplier::getName, erpSupplier.getName());
        }
        if (StringUtils.isNotBlank(erpSupplier.getContact())) {
            lqw.like(ErpSupplier::getContact, erpSupplier.getContact());
        }
        if (StringUtils.isNotBlank(erpSupplier.getMobile())) {
            lqw.like(ErpSupplier::getMobile, erpSupplier.getMobile());
        }
        if (StringUtils.isNotBlank(erpSupplier.getPhone())) {
            lqw.like(ErpSupplier::getPhone, erpSupplier.getPhone());
        }
        if (StringUtils.isNotBlank(erpSupplier.getEmail())) {
            lqw.like(ErpSupplier::getEmail, erpSupplier.getEmail());
        }
        if (StringUtils.isNotBlank(erpSupplier.getDepositBank())) {
            lqw.like(ErpSupplier::getDepositBank, erpSupplier.getDepositBank());
        }
        if (StringUtils.isNotBlank(erpSupplier.getDepositAccount())) {
            lqw.like(ErpSupplier::getDepositAccount, erpSupplier.getDepositAccount());
        }
        if (StringUtils.isNotBlank(erpSupplier.getPayableCurrency())) {
            lqw.like(ErpSupplier::getPayableCurrency, erpSupplier.getPayableCurrency());
        }
        if (erpSupplier.getStatus() != null) {
            lqw.eq(ErpSupplier::getStatus, erpSupplier.getStatus());
        }
        if (StringUtils.isNotBlank(erpSupplier.getCountry())) {
            lqw.like(ErpSupplier::getCountry, erpSupplier.getCountry());
        }
        lqw.orderByDesc(ErpSupplier::getId);
        List<ErpSupplier> list = iErpSupplierService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出【供应商】列表
     */
    @PreAuthorize("@ss.hasPermi('erp:supplier:export')")
    @Log(title = "【导出供应商列表】", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpSupplier erpSupplier) {
        LambdaQueryWrapper<ErpSupplier> lqw = new LambdaQueryWrapper<>(erpSupplier);
        lqw.orderByDesc(ErpSupplier::getId);
        List<ErpSupplier> list = iErpSupplierService.list(lqw);
        ExcelUtil<ErpSupplier> util = new ExcelUtil<>(ErpSupplier.class);
        return util.exportExcel(list, "supplier");
    }

    /**
     * 获取【供应商】详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:supplier:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierService.getById(id));
    }

    /**
     * 新增【供应商】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplier:add')")
    @Log(title = "【新增供应商】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpSupplier erpSupplier) {
        boolean result = iErpSupplierService.save(erpSupplier);
        if (result) {
            ErpSupplierAccount supplierAccount = new ErpSupplierAccount();
            supplierAccount.setSupplierId(erpSupplier.getId());
            supplierAccount.setAccountNo(String.valueOf((int) ((Math.random() * 9 + 1) * 100000)));
            supplierAccount.setAvailableBalance(BigDecimal.ZERO);
            supplierAccount.setName(erpSupplier.getName());
            supplierAccount.setCreateTime(new Date());
            erpSupplierAccountService.save(supplierAccount);
        } else {
            return toAjax(0);
        }
        return toAjax(1);
    }

    /**
     * 修改【供应商】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplier:edit')")
    @Log(title = "【修改供应商】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpSupplier erpSupplier) {
        return toAjax(iErpSupplierService.updateById(erpSupplier) ? 1 : 0);
    }

    /**
     * 删除【供应商】
     */
    @PreAuthorize("@ss.hasPermi('erp:supplier:remove')")
    @Log(title = "【删除供应商】", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            ErpSupplierAccount supplierAccount = erpSupplierAccountService.getOne(new LambdaQueryWrapper<ErpSupplierAccount>()
                    .eq(ErpSupplierAccount::getSupplierId, id));
            List<ErpWarehouseProducts> warehouseProducts = erpWarehouseProductsService.list(new LambdaQueryWrapper<ErpWarehouseProducts>()
                    .eq(ErpWarehouseProducts::getSupplierId, id));
            if (supplierAccount.getAvailableBalance().signum() > 0) {
                return AjaxResult.error("该供应商的账户余额不为零，不能删除");
            } else if (warehouseProducts != null && warehouseProducts.size() > 0) {
                return AjaxResult.error("该供应商已使用不能删除");
            } else {
                iErpSupplierService.removeById(id);
                erpSupplierAccountService.removeById(supplierAccount.getId());
            }
        }
        return AjaxResult.success();
    }

    /**
     * 【供应商】详细
     */
    @PreAuthorize("@ss.hasPermi('erp:supplier:detail')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpSupplierService.getById(id));
    }


    @GetMapping("/listForOptions")
    public TableDataInfo listForOptions(ErpSupplier erpSupplier) {
        LambdaQueryWrapper<ErpSupplier> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpSupplier.getCode())) {
            lqw.eq(ErpSupplier::getCode, erpSupplier.getCode());
        }
        if (StringUtils.isNotBlank(erpSupplier.getName())) {
            lqw.like(ErpSupplier::getName, erpSupplier.getName());
        }
        if (StringUtils.isNotBlank(erpSupplier.getContact())) {
            lqw.like(ErpSupplier::getContact, erpSupplier.getContact());
        }
        if (StringUtils.isNotBlank(erpSupplier.getMobile())) {
            lqw.like(ErpSupplier::getMobile, erpSupplier.getMobile());
        }
        if (StringUtils.isNotBlank(erpSupplier.getPhone())) {
            lqw.like(ErpSupplier::getPhone, erpSupplier.getPhone());
        }
        if (StringUtils.isNotBlank(erpSupplier.getEmail())) {
            lqw.like(ErpSupplier::getEmail, erpSupplier.getEmail());
        }
        if (StringUtils.isNotBlank(erpSupplier.getDepositBank())) {
            lqw.like(ErpSupplier::getDepositBank, erpSupplier.getDepositBank());
        }
        if (StringUtils.isNotBlank(erpSupplier.getDepositAccount())) {
            lqw.like(ErpSupplier::getDepositAccount, erpSupplier.getDepositAccount());
        }
        if (StringUtils.isNotBlank(erpSupplier.getPayableCurrency())) {
            lqw.like(ErpSupplier::getPayableCurrency, erpSupplier.getPayableCurrency());
        }
        if (erpSupplier.getStatus() != null) {
            lqw.eq(ErpSupplier::getStatus, erpSupplier.getStatus());
        }
        List<ErpSupplier> list = iErpSupplierService.list(lqw);
        return getDataTable(list);
    }
}
