package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.domain.ShopAdjustCurrentAccount;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.service.IShopAdjustCurrentAccountService;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
/**
 * 流水调整Controller
 *
 * @author ruoyi
 * @date 2022-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/adjustCurrentAccount" )
public class ShopAdjustCurrentAccountController extends BaseController {
    private final IShopAdjustCurrentAccountService iShopAdjustCurrentAccountService;
    private final IErpAccountChangeHistoryService iErpAccountChangeHistoryService;
    private final IShopOrderService iShopOrderService;
    private final TokenService tokenService;
    /**
     * 查询流水调整列表
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustCurrentAccount:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopAdjustCurrentAccount queryForm)
    {
        startPage();
        List<ShopAdjustCurrentAccount> list = iShopAdjustCurrentAccountService.selectList(queryForm);
        return getDataTable(list);
    }

    /**
     * 导出流水调整列表
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustCurrentAccount:export')" )
    @Log(title = "流水调整" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopAdjustCurrentAccount shopAdjustCurrentAccount) {
        LambdaQueryWrapper<ShopAdjustCurrentAccount> lqw = new LambdaQueryWrapper<>(shopAdjustCurrentAccount);
        List<ShopAdjustCurrentAccount> list = iShopAdjustCurrentAccountService.list(lqw);
        ExcelUtil<ShopAdjustCurrentAccount> util = new ExcelUtil<>(ShopAdjustCurrentAccount. class);
        return util.exportExcel(list, "adjustCurrentAccount" );
    }

    /**
     * 获取流水调整详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustCurrentAccount:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopAdjustCurrentAccountService.getById(id));
    }

    /**
     * 新增流水调整
     */
    @PreAuthorize("@ss.hasPermi('shop:adjustCurrentAccount:add')" )
    @Log(title = "流水调整" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopAdjustCurrentAccount shopAdjustCurrentAccount,HttpServletRequest request)  throws IOException {
        LambdaQueryWrapper<ErpAccountChangeHistory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpAccountChangeHistory::getOriginalNo,shopAdjustCurrentAccount.getOriginalNo());
        List<ErpAccountChangeHistory> erpAccountChangeHistories = iErpAccountChangeHistoryService.list(lqw);
        logger.info("===erpAccountChangeHistories===");

        if(erpAccountChangeHistories.size()>0) {
            return AjaxResult.error("该订单号流水已经存在，禁止操作！");
        }
        ShopOrder shopOrder = iShopOrderService.getByOrderSn(shopAdjustCurrentAccount.getOriginalNo());
        if(shopOrder==null) {
            return AjaxResult.error("该订单号不存在，禁止操作！");
        }
        LoginUser loginUser = tokenService.getLoginUser(request);
        shopAdjustCurrentAccount.setOperationId(loginUser.getUser().getId());
        return toAjax(iShopAdjustCurrentAccountService.handleCurrentAccount(shopAdjustCurrentAccount,shopOrder) ? 1 : 0);
    }
}
