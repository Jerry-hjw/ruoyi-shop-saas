package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.service.IShopBankAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 银行账户__REDACTED_PASSWORD__
 *
 * @author ruoyi
 * @date 2021-05-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/bankAccount" )
public class ShopBankAccountController extends BaseController {

    private final IShopBankAccountService iShopBankAccountService;

    /**
     * 查询银行账户列表
     */
    @PreAuthorize("@ss.hasPermi('shop:bankAccount:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopBankAccount shopBankAccount)
    {
        startPage();
        LambdaQueryWrapper<ShopBankAccount> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopBankAccount.getAccountName())){
            lqw.like(ShopBankAccount::getAccountName ,shopBankAccount.getAccountName());
        }
        if (StringUtils.isNotBlank(shopBankAccount.getIdentityCard())){
            lqw.like(ShopBankAccount::getIdentityCard ,shopBankAccount.getIdentityCard());
        }
        if (StringUtils.isNotBlank(shopBankAccount.getBankName())){
            lqw.like(ShopBankAccount::getBankName ,shopBankAccount.getBankName());
        }
        if (StringUtils.isNotBlank(shopBankAccount.getAccountNo())){
            lqw.like(ShopBankAccount::getAccountNo ,shopBankAccount.getAccountNo());
        }
        if (StringUtils.isNotBlank(shopBankAccount.getPhone())){
            lqw.like(ShopBankAccount::getPhone ,shopBankAccount.getPhone());
        }
        if (shopBankAccount.getIsDefault() != null){
            lqw.like(ShopBankAccount::getIsDefault ,shopBankAccount.getIsDefault());
        }
        List<ShopBankAccount> list = iShopBankAccountService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出银行账户列表
     */
    @PreAuthorize("@ss.hasPermi('shop:bankAccount:export')" )
    @Log(title = "银行账户" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopBankAccount shopBankAccount) {
        LambdaQueryWrapper<ShopBankAccount> lqw = new LambdaQueryWrapper<>(shopBankAccount);
        List<ShopBankAccount> list = iShopBankAccountService.list(lqw);
        ExcelUtil<ShopBankAccount> util = new ExcelUtil<>(ShopBankAccount.class);
        return util.exportExcel(list, "bankAccount" );
    }

    /**
     * 获取银行账户详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:bankAccount:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopBankAccountService.getById(id));
    }

    /**
     * 新增银行账户
     */
    @PreAuthorize("@ss.hasPermi('shop:bankAccount:add')" )
    @Log(title = "银行账户" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopBankAccount shopBankAccount) {
        return toAjax(iShopBankAccountService.save(shopBankAccount) ? 1 : 0);
    }

    /**
     * 修改银行账户
     */
    @PreAuthorize("@ss.hasPermi('shop:bankAccount:edit')" )
    @Log(title = "银行账户" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopBankAccount shopBankAccount) {
        return toAjax(iShopBankAccountService.updateById(shopBankAccount) ? 1 : 0);
    }

    /**
     * 删除银行账户
     */
    @PreAuthorize("@ss.hasPermi('shop:bankAccount:remove')" )
    @Log(title = "银行账户" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopBankAccountService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 银行账户详细
     */
    @PreAuthorize("@ss.hasPermi('shop:bankAccount:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopBankAccountService.getById(id));
    }
}
