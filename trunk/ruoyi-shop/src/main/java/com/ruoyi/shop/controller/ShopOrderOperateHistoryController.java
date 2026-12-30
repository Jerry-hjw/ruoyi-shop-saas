package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopOrderOperateHistory;
import com.ruoyi.shop.service.IShopOrderOperateHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 订单操作历史记录Controller
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/orderOperateHistory" )
public class ShopOrderOperateHistoryController extends BaseController {

    private final IShopOrderOperateHistoryService iShopOrderOperateHistoryService;

    /**
     * 查询订单操作历史记录列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderOperateHistory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOrderOperateHistory shopOrderOperateHistory)
    {
        startPage();
        LambdaQueryWrapper<ShopOrderOperateHistory> lqw = new LambdaQueryWrapper<>();
        List<ShopOrderOperateHistory> list = iShopOrderOperateHistoryService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出订单操作历史记录列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderOperateHistory:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopOrderOperateHistory shopOrderOperateHistory) {
        LambdaQueryWrapper<ShopOrderOperateHistory> lqw = new LambdaQueryWrapper<>(shopOrderOperateHistory);
        List<ShopOrderOperateHistory> list = iShopOrderOperateHistoryService.list(lqw);
        ExcelUtil<ShopOrderOperateHistory> util = new ExcelUtil<>(ShopOrderOperateHistory.class);
        return util.exportExcel(list, "orderOperateHistory" );
    }

    /**
     * 获取订单操作历史记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:orderOperateHistory:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderOperateHistoryService.getById(id));
    }

    /**
     * 新增订单操作历史记录
     */
    @PreAuthorize("@ss.hasPermi('shop:orderOperateHistory:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopOrderOperateHistory shopOrderOperateHistory) {
        return toAjax(iShopOrderOperateHistoryService.save(shopOrderOperateHistory) ? 1 : 0);
    }

    /**
     * 修改订单操作历史记录
     */
    @PreAuthorize("@ss.hasPermi('shop:orderOperateHistory:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOrderOperateHistory shopOrderOperateHistory) {
        return toAjax(iShopOrderOperateHistoryService.updateById(shopOrderOperateHistory) ? 1 : 0);
    }

    /**
     * 删除订单操作历史记录
     */
    @PreAuthorize("@ss.hasPermi('shop:orderOperateHistory:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopOrderOperateHistoryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 订单操作历史记录详细
     */
    @PreAuthorize("@ss.hasPermi('shop:orderOperateHistory:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderOperateHistoryService.getById(id));
    }
}
