package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopProductFullReduction;
import com.ruoyi.shop.service.IShopProductFullReductionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 产品满减(只针对同商品)Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/reduction" )
public class ShopProductFullReductionController extends BaseController {

    private final IShopProductFullReductionService iShopProductFullReductionService;

    /**
     * 查询产品满减(只针对同商品)列表
     */
    @PreAuthorize("@ss.hasPermi('shop:reduction:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProductFullReduction shopProductFullReduction)
    {
        startPage();
        LambdaQueryWrapper<ShopProductFullReduction> lqw = new LambdaQueryWrapper<>();
        List<ShopProductFullReduction> list = iShopProductFullReductionService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出产品满减(只针对同商品)列表
     */
    @PreAuthorize("@ss.hasPermi('shop:reduction:export')" )
    @Log(title = "产品满减(只针对同商品)" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopProductFullReduction shopProductFullReduction) {
        LambdaQueryWrapper<ShopProductFullReduction> lqw = new LambdaQueryWrapper<>(shopProductFullReduction);
        List<ShopProductFullReduction> list = iShopProductFullReductionService.list(lqw);
        ExcelUtil<ShopProductFullReduction> util = new ExcelUtil<>(ShopProductFullReduction.class);
        return util.exportExcel(list, "reduction" );
    }

    /**
     * 获取产品满减(只针对同商品)详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:reduction:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductFullReductionService.getById(id));
    }

    /**
     * 新增产品满减(只针对同商品)
     */
    @PreAuthorize("@ss.hasPermi('shop:reduction:add')" )
    @Log(title = "产品满减(只针对同商品)" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopProductFullReduction shopProductFullReduction) {
        return toAjax(iShopProductFullReductionService.save(shopProductFullReduction) ? 1 : 0);
    }

    /**
     * 修改产品满减(只针对同商品)
     */
    @PreAuthorize("@ss.hasPermi('shop:reduction:edit')" )
    @Log(title = "产品满减(只针对同商品)" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductFullReduction shopProductFullReduction) {
        return toAjax(iShopProductFullReductionService.updateById(shopProductFullReduction) ? 1 : 0);
    }

    /**
     * 删除产品满减(只针对同商品)
     */
    @PreAuthorize("@ss.hasPermi('shop:reduction:remove')" )
    @Log(title = "产品满减(只针对同商品)" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopProductFullReductionService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 产品满减(只针对同商品)详细
     */
    @PreAuthorize("@ss.hasPermi('shop:reduction:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductFullReductionService.getById(id));
    }
}
