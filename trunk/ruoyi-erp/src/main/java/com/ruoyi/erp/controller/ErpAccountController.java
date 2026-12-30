package com.ruoyi.erp.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.erp.service.IErpAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 账户管理Controller
 *
 * @author ruoyi
 * @date 2021-04-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/erp/account")
public class ErpAccountController extends BaseController {

    private final IErpAccountService iErpAccountService;

    /**
     * 查询账户管理列表
     */
    @PreAuthorize("@ss.hasPermi('erp:account:list')")
    @GetMapping("/list")
    public TableDataInfo list(ErpAccount erpAccount) {
        startPage();
        LambdaQueryWrapper<ErpAccount> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(erpAccount.getName())) {
            lqw.like(ErpAccount::getName, erpAccount.getName());
        }
        if (StringUtils.isNotBlank(erpAccount.getAccountNo())) {
            lqw.like(ErpAccount::getAccountNo, erpAccount.getAccountNo());
        }
        if (erpAccount.getType() != null) {
            lqw.like(ErpAccount::getType, erpAccount.getType());
        }
        if (erpAccount.getAvailableBalance() != null) {
            lqw.like(ErpAccount::getAvailableBalance, erpAccount.getAvailableBalance());
        }
        if (erpAccount.getFrozenBalance() != null) {
            lqw.like(ErpAccount::getFrozenBalance, erpAccount.getFrozenBalance());
        }
        lqw.orderByDesc(ErpAccount::getCreateTime);
        List<ErpAccount> list = iErpAccountService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出账户管理列表
     */
    @PreAuthorize("@ss.hasPermi('erp:account:export')")
    @Log(title = "账户管理", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(ErpAccount erpAccount) {
        LambdaQueryWrapper<ErpAccount> lqw = new LambdaQueryWrapper<>(erpAccount);
        List<ErpAccount> list = iErpAccountService.list(lqw);
        ExcelUtil<ErpAccount> util = new ExcelUtil<>(ErpAccount.class);
        return util.exportExcel(list, "account");
    }

    /**
     * 获取账户管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('erp:account:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpAccountService.getById(id));
    }

    /**
     * 新增账户管理
     */
    @PreAuthorize("@ss.hasPermi('erp:account:add')")
    @Log(title = "账户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ErpAccount erpAccount) {
        return toAjax(iErpAccountService.save(erpAccount) ? 1 : 0);
    }

    /**
     * 修改账户管理
     */
    @PreAuthorize("@ss.hasPermi('erp:account:edit')")
    @Log(title = "账户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ErpAccount erpAccount) {
        return toAjax(iErpAccountService.updateById(erpAccount) ? 1 : 0);
    }

    /**
     * 删除账户管理
     */
    @PreAuthorize("@ss.hasPermi('erp:account:remove')")
    @Log(title = "账户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iErpAccountService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 账户管理详细
     */
    @PreAuthorize("@ss.hasPermi('erp:account:list')")
    @GetMapping(value = "/details/{id}")
    public AjaxResult details(@PathVariable("id") Long id) {
        return AjaxResult.success(iErpAccountService.getById(id));
    }
}
