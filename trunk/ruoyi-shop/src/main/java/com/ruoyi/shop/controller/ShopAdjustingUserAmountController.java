package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.domain.ShopAdjustingUserAmount;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.service.IShopAdjustingUserAmountService;
import com.ruoyi.shop.service.IShopMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 账户调整申请Controller
 *
 * @author ruoyi
 * @date 2022-04-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/adjustingUserAmount" )
public class ShopAdjustingUserAmountController extends BaseController {
    private final IErpAccountService erpAccountService;
    private final IShopAdjustingUserAmountService iShopAdjustingUserAmountService;
    private final IShopMemberService shopMemberService;
    @Autowired
    protected TokenService tokenService;
    /**
     * 查询账户调整申请列表
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustingUserAmount:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopAdjustingUserAmount queryForm)
    {
        startPage();
        List<ShopAdjustingUserAmount> list = iShopAdjustingUserAmountService.selectList(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出账户调整申请列表
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustingUserAmount:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopAdjustingUserAmount shopAdjustingUserAmount) {
        LambdaQueryWrapper<ShopAdjustingUserAmount> lqw = new LambdaQueryWrapper<>(shopAdjustingUserAmount);
        List<ShopAdjustingUserAmount> list = iShopAdjustingUserAmountService.list(lqw);
        ExcelUtil<ShopAdjustingUserAmount> util = new ExcelUtil<>(ShopAdjustingUserAmount.class);
        return util.exportExcel(list, "adjustingUserAmount" );
    }

    /**
     * 获取账户调整申请详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustingUserAmount:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopAdjustingUserAmountService.getById(id));
    }

    /**
     * 新增账户调整申请
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustingUserAmount:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopAdjustingUserAmount shopAdjustingUserAmount, HttpServletRequest request)  throws IOException {
        LoginUser loginUser = tokenService.getLoginUser(request);
        shopAdjustingUserAmount.setCreator(loginUser.getUser().getId());
        if(shopAdjustingUserAmount.getSubAccountType().equals(0)) {
            ShopMember shopMember = shopMemberService.getById(shopAdjustingUserAmount.getAccountId());
            ErpAccount erpAccount = erpAccountService.getDistributorAccountById(shopMember.getDistributorId());
            if(erpAccount==null) {
                return AjaxResult.error("未知用户！ 禁止操作！");
            }

            if((erpAccount.getAvailableBalance().subtract(shopAdjustingUserAmount.getAmount())).compareTo(BigDecimal.ZERO)<0) {
                return AjaxResult.error("用户金额不足扣除！ 禁止操作！");
            }

        }
        return toAjax(iShopAdjustingUserAmountService.save(shopAdjustingUserAmount) ? 1 : 0);
    }

    /**
     * 修改账户调整申请
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustingUserAmount:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopAdjustingUserAmount shopAdjustingUserAmount, HttpServletRequest request)  throws IOException {

        ShopAdjustingUserAmount result = this.iShopAdjustingUserAmountService.getById(shopAdjustingUserAmount.getId());
        if(shopAdjustingUserAmount.getSubAccountType()!=null && !shopAdjustingUserAmount.getSubAccountType().equals(1)) {
            ShopMember shopMember = shopMemberService.getById(shopAdjustingUserAmount.getAccountId());
            ErpAccount erpAccount = erpAccountService.getDistributorAccountById(shopMember.getDistributorId());
            if(erpAccount==null) {
                return AjaxResult.error("未知用户！ 禁止操作！");
            }

            if((erpAccount.getAvailableBalance().subtract(shopAdjustingUserAmount.getAmount())).compareTo(BigDecimal.ZERO)<0) {
                return AjaxResult.error("用户金额不足！ 禁止操作！");
            }
        }

        if(shopAdjustingUserAmount.getStatus().equals(2)) {
            logger.info("审核通过 需要处理！");
            ShopMember shopMember = shopMemberService.getById(result.getAccountId());
            ErpAccount erpAccount = erpAccountService.getDistributorAccountById(shopMember.getDistributorId());
            if(erpAccount==null) {
                return AjaxResult.error("未知用户！ 禁止操作！");
            }

            if(result.getSubAccountType().equals(0) && (erpAccount.getAvailableBalance().subtract(result.getAmount())).compareTo(BigDecimal.ZERO)<0) {
                return AjaxResult.error("用户金额不足！ 禁止操作！");
            }
            //插入不需要解冻的流水
            Boolean handleResult = iShopAdjustingUserAmountService.handle(result,shopAdjustingUserAmount);
            if(!handleResult) {
               return AjaxResult.error("处理失败！请联系管理员");
            }
            LoginUser loginUser = tokenService.getLoginUser(request);
            shopAdjustingUserAmount.setApprover(loginUser.getUser().getId());
            shopAdjustingUserAmount.setApproveTime(new Date());
        }
        if(shopAdjustingUserAmount.getStatus().equals(1)) {
            LoginUser loginUser = tokenService.getLoginUser(request);
            shopAdjustingUserAmount.setApprover(loginUser.getUser().getId());
            shopAdjustingUserAmount.setApproveTime(new Date());
        }
        return toAjax(iShopAdjustingUserAmountService.updateById(shopAdjustingUserAmount) ? 1 : 0);
    }

    /**
     * 删除账户调整申请
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustingUserAmount:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopAdjustingUserAmountService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 账户调整申请详细
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustingUserAmount:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopAdjustingUserAmountService.getById(id));
    }

}
