package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.shop.domain.ShopChangeExchange;
import com.ruoyi.shop.model.ShopChangeExchangeModel;
import com.ruoyi.shop.service.IShopChangeExchangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 汇率变动Controller
 *
 * @author ruoyi
 * @date 2023-08-30
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/changeExchange" )
public class ShopChangeExchangeController extends BaseController {

    private final IShopChangeExchangeService iShopChangeExchangeService;

    private final TokenService tokenService;

    /**
     * 查询汇率变动列表
     */
    @PreAuthorize("@ss.hasPermi('shop:changeExchange:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopChangeExchangeModel model)
    {
        startPage();
        LambdaQueryWrapper<ShopChangeExchange> lqw = new LambdaQueryWrapper<ShopChangeExchange>();
        if (StringUtils.isNotNull(model.getId())) {
            lqw.eq(ShopChangeExchange::getId, model.getId());
        }

        if (StringUtils.isNotNull(model.getStatus())) {
            lqw.eq(ShopChangeExchange::getStatus, model.getStatus());
        }

        if (StringUtils.isNotNull(model.getCreateTime())) {
            lqw.between(ShopChangeExchange::getCreateTime, model.getCreateTimeBegin(),model.getCreateTimeEnd());
        }

        if (StringUtils.isNotNull(model.getApproveTime())) {
            lqw.between(ShopChangeExchange::getApproveTime, model.getApproveTimeBegin(),model.getApproveTimeEnd());
        }

        /*if (StringUtils.isNotNull(model.getId())) {
            lqw.eq(ShopChangeExchange::getId, model.getId());
        }

        if (StringUtils.isNotNull(model.getId())) {
            lqw.eq(ShopChangeExchange::getId, model.getId());
        }

        if (StringUtils.isNotNull(model.getId())) {
            lqw.eq(ShopChangeExchange::getId, model.getId());
        }*/
        lqw.orderByDesc(ShopChangeExchange::getId);
        List<ShopChangeExchange> list = iShopChangeExchangeService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出汇率变动列表
     */
    @PreAuthorize("@ss.hasPermi('shop:changeExchange:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopChangeExchange shopChangeExchange) {
        LambdaQueryWrapper<ShopChangeExchange> lqw = new LambdaQueryWrapper<ShopChangeExchange>(shopChangeExchange);
        List<ShopChangeExchange> list = iShopChangeExchangeService.list(lqw);
        ExcelUtil<ShopChangeExchange> util = new ExcelUtil<ShopChangeExchange>(ShopChangeExchange. class);
        return util.exportExcel(list, "exchange" );
    }


    /**
     * 新增汇率变动
     */
//    @PreAuthorize("@ss.hasPermi('shop:changeExchange:add')" )
    @PostMapping
    @RepeatSubmit
    public AjaxResult add(@RequestBody ShopChangeExchangeModel model ) {

        Long userId = tokenService.getLoginUser(ServletUtils.getRequest()).getUser().getId();
        model.setCreator(userId);
        return toAjax(iShopChangeExchangeService.saveChangeExchange(model) ? 1 : 0);
    }

    /**
     * 修改汇率变动
     */
    @PreAuthorize("@ss.hasPermi('shop:changeExchange:update')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopChangeExchangeModel model) {
        return toAjax(iShopChangeExchangeService.modifyChangeExchange(model) ? 1 : 0);
    }


    /**
     * 获取汇率单详细
     */
//    @PreAuthorize("@ss.hasPermi('shop:changeExchange:update')" )
    @GetMapping("/{id}")
    public AjaxResult getDetail(@PathVariable Long id) {
        return AjaxResult.success(iShopChangeExchangeService.getModelById(id));
    }

    /**
     * 删除汇率变动
     */
    @PreAuthorize("@ss.hasPermi('shop:changeExchange:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopChangeExchangeService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }


    /**
     * 审批汇率单
     */
//    @PreAuthorize("@ss.hasPermi('shop:changeExchange:remove')" )
    @PutMapping("/doApprove" )
    public AjaxResult approveChangeExchange(@RequestBody ShopChangeExchangeModel model) {
        Long userId = tokenService.getLoginUser(ServletUtils.getRequest()).getUser().getId();
        model.setApprover(userId);
        return toAjax(iShopChangeExchangeService.approvalChangeExchange(model) ? 1 : 0);
    }



    /**
     * 取消汇率单
     */
//    @PreAuthorize("@ss.hasPermi('shop:changeExchange:doAudit')" )
    /*@PutMapping("/doCancel" )
    public AjaxResult cancelChangeExchange(ShopChangeExchangeModel model) {
        return toAjax(iShopChangeExchangeService.cancelChangeExchange(model) ? 1 : 0);
    }*/

    /**
     * 审批汇率变动
     */
//    @PreAuthorize("@ss.hasPermi('shop:changeExchange:check')" )
//    @PostMapping("/check")
//    public AjaxResult check(@RequestBody ShopChangeExchange shopChangeExchange) {
//        LoginUser loginUser = this.tokenService.getLoginUser(request);
//        return toAjax(iShopChangeExchangeService.checkChangeProductPrice(form, loginUser));
//    }

}
