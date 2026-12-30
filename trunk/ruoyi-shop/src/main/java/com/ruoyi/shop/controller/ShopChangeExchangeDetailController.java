package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopChangeExchangeDetail;
import com.ruoyi.shop.service.IShopChangeExchangeDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * shop_change_exchange_detailController
 *
 * @author ruoyi
 * @date 2023-09-21
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/detail" )
public class ShopChangeExchangeDetailController extends BaseController {

    private final IShopChangeExchangeDetailService iShopChangeExchangeDetailService;

    /**
     * 查询shop_change_exchange_detail列表
     */
    @PreAuthorize("@ss.hasPermi('shop:detail:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopChangeExchangeDetail shopChangeExchangeDetail)
    {
        startPage();
        LambdaQueryWrapper<ShopChangeExchangeDetail> lqw = new LambdaQueryWrapper<ShopChangeExchangeDetail>();
        List<ShopChangeExchangeDetail> list = iShopChangeExchangeDetailService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出shop_change_exchange_detail列表
     */
    @PreAuthorize("@ss.hasPermi('shop:detail:export')" )
    @Log(title = "shop_change_exchange_detail" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopChangeExchangeDetail shopChangeExchangeDetail) {
        LambdaQueryWrapper<ShopChangeExchangeDetail> lqw = new LambdaQueryWrapper<ShopChangeExchangeDetail>(shopChangeExchangeDetail);
        List<ShopChangeExchangeDetail> list = iShopChangeExchangeDetailService.list(lqw);
        ExcelUtil<ShopChangeExchangeDetail> util = new ExcelUtil<ShopChangeExchangeDetail>(ShopChangeExchangeDetail. class);
        return util.exportExcel(list, "detail" );
    }

    /**
     * 获取shop_change_exchange_detail详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:detail:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopChangeExchangeDetailService.getById(id));
    }

    /**
     * 新增shop_change_exchange_detail
     */
    @PreAuthorize("@ss.hasPermi('shop:detail:add')" )
    @Log(title = "shop_change_exchange_detail" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopChangeExchangeDetail shopChangeExchangeDetail) {
        return toAjax(iShopChangeExchangeDetailService.save(shopChangeExchangeDetail) ? 1 : 0);
    }

    /**
     * 修改shop_change_exchange_detail
     */
    @PreAuthorize("@ss.hasPermi('shop:detail:edit')" )
    @Log(title = "shop_change_exchange_detail" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopChangeExchangeDetail shopChangeExchangeDetail) {
        return toAjax(iShopChangeExchangeDetailService.updateById(shopChangeExchangeDetail) ? 1 : 0);
    }

    /**
     * 删除shop_change_exchange_detail
     */
    @PreAuthorize("@ss.hasPermi('shop:detail:remove')" )
    @Log(title = "shop_change_exchange_detail" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopChangeExchangeDetailService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * shop_change_exchange_detail详细
     */
    @PreAuthorize("@ss.hasPermi('shop:detail:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopChangeExchangeDetailService.getById(id));
    }
}
