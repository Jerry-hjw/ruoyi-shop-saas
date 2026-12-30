package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopProductLadder;
import com.ruoyi.shop.service.IShopProductLadderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 产品阶梯价格(只针对同商品)Controller
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/ladder" )
public class ShopProductLadderController extends BaseController {

    private final IShopProductLadderService iShopProductLadderService;

    /**
     * 查询产品阶梯价格(只针对同商品)列表
     */
    @PreAuthorize("@ss.hasPermi('shop:ladder:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopProductLadder shopProductLadder)
    {
        startPage();
        LambdaQueryWrapper<ShopProductLadder> lqw = new LambdaQueryWrapper<>();
        List<ShopProductLadder> list = iShopProductLadderService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出产品阶梯价格(只针对同商品)列表
     */
    @PreAuthorize("@ss.hasPermi('shop:ladder:export')" )
    @Log(title = "产品阶梯价格(只针对同商品)" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopProductLadder shopProductLadder) {
        LambdaQueryWrapper<ShopProductLadder> lqw = new LambdaQueryWrapper<>(shopProductLadder);
        List<ShopProductLadder> list = iShopProductLadderService.list(lqw);
        ExcelUtil<ShopProductLadder> util = new ExcelUtil<>(ShopProductLadder.class);
        return util.exportExcel(list, "ladder" );
    }

    /**
     * 获取产品阶梯价格(只针对同商品)详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:ladder:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductLadderService.getById(id));
    }

    /**
     * 新增产品阶梯价格(只针对同商品)
     */
    @PreAuthorize("@ss.hasPermi('shop:ladder:add')" )
    @Log(title = "产品阶梯价格(只针对同商品)" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopProductLadder shopProductLadder) {
        return toAjax(iShopProductLadderService.save(shopProductLadder) ? 1 : 0);
    }

    /**
     * 修改产品阶梯价格(只针对同商品)
     */
    @PreAuthorize("@ss.hasPermi('shop:ladder:edit')" )
    @Log(title = "产品阶梯价格(只针对同商品)" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductLadder shopProductLadder) {
        return toAjax(iShopProductLadderService.updateById(shopProductLadder) ? 1 : 0);
    }

    /**
     * 删除产品阶梯价格(只针对同商品)
     */
    @PreAuthorize("@ss.hasPermi('shop:ladder:remove')" )
    @Log(title = "产品阶梯价格(只针对同商品)" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopProductLadderService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 产品阶梯价格(只针对同商品)详细
     */
    @PreAuthorize("@ss.hasPermi('shop:ladder:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductLadderService.getById(id));
    }
}
