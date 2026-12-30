package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopRate;
import com.ruoyi.shop.service.IShopRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 商城税率模板Controller
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/rate" )
public class ShopRateController extends BaseController {

    private final IShopRateService iShopRateService;

    /**
     * 查询商城税率模板列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rate:list')")
    @GetMapping("/list")
    public AjaxResult list(ShopRate shopRate)
    {
//        startPage();
        LambdaQueryWrapper<ShopRate> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopRate::getRateTemplateId,shopRate.getRateTemplateId());
        ShopRate rate = iShopRateService.getOne(lqw);
        return AjaxResult.success(rate);
    }

    /**
     * 导出商城税率模板列表
     */
    @PreAuthorize("@ss.hasPermi('shop:rate:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopRate shopRate) {
        LambdaQueryWrapper<ShopRate> lqw = new LambdaQueryWrapper<>(shopRate);
        List<ShopRate> list = iShopRateService.list(lqw);
        ExcelUtil<ShopRate> util = new ExcelUtil<>(ShopRate.class);
        return util.exportExcel(list, "rate" );
    }

    /**
     * 获取商城税率模板详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:rate:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopRateService.getById(id));
    }

    /**
     * 新增商城税率模板
     */
    @PreAuthorize("@ss.hasPermi('shop:rate:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopRate shopRate) {
        shopRate.setCreateTime(new Date());
        return toAjax(iShopRateService.save(shopRate) ? 1 : 0);
    }

    /**
     * 修改商城税率模板
     */
    @PreAuthorize("@ss.hasPermi('shop:rate:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopRate shopRate) {
        return toAjax(iShopRateService.updateById(shopRate) ? 1 : 0);
    }

    /**
     * 删除商城税率模板
     */
    @PreAuthorize("@ss.hasPermi('shop:rate:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopRateService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商城税率模板详细
     */
    @PreAuthorize("@ss.hasPermi('shop:rate:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopRateService.getById(id));
    }
}
