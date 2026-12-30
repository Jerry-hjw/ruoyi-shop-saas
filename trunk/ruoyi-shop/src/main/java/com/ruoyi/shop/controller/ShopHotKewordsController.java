package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopHotKeywords;
import com.ruoyi.shop.service.IShopHotKeywordsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品搜索关键字Controller
 *
 * @author ruoyi
 * @date 2021-05-08
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopHotKewords" )
public class ShopHotKewordsController extends BaseController {

    private final IShopHotKeywordsService iShopHotKeywordsService;

    /**
     * 查询商品搜索关键字列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopHotKewords:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopHotKeywords shopHotKeywords)
    {
        startPage();
        LambdaQueryWrapper<ShopHotKeywords> lqw = new LambdaQueryWrapper<>();
        List<ShopHotKeywords> list = iShopHotKeywordsService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品搜索关键字列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopHotKewords:export')" )
    @Log(title = "商品搜索关键字" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopHotKeywords shopHotKeywords) {
        LambdaQueryWrapper<ShopHotKeywords> lqw = new LambdaQueryWrapper<>(shopHotKeywords);
        List<ShopHotKeywords> list = iShopHotKeywordsService.list(lqw);
        ExcelUtil<ShopHotKeywords> util = new ExcelUtil<>(ShopHotKeywords.class);
        return util.exportExcel(list, "shopHotKewords" );
    }

    /**
     * 获取商品搜索关键字详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:shopHotKewords:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopHotKeywordsService.getById(id));
    }

    /**
     * 新增商品搜索关键字
     */
    @PreAuthorize("@ss.hasPermi('shop:shopHotKewords:add')" )
    @Log(title = "商品搜索关键字" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopHotKeywords shopHotKeywords) {
        return toAjax(iShopHotKeywordsService.save(shopHotKeywords) ? 1 : 0);
    }

    /**
     * 修改商品搜索关键字
     */
    @PreAuthorize("@ss.hasPermi('shop:shopHotKewords:edit')" )
    @Log(title = "商品搜索关键字" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopHotKeywords shopHotKeywords) {
        return toAjax(iShopHotKeywordsService.updateById(shopHotKeywords) ? 1 : 0);
    }

    /**
     * 删除商品搜索关键字
     */
    @PreAuthorize("@ss.hasPermi('shop:shopHotKewords:remove')" )
    @Log(title = "商品搜索关键字" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopHotKeywordsService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品搜索关键字详细
     */
    @PreAuthorize("@ss.hasPermi('shop:shopHotKewords:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopHotKeywordsService.getById(id));
    }
}
