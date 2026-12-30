package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopCartItem;
import com.ruoyi.shop.service.IShopCartItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 购物车Controller
 *
 * @author ruoyi
 * @date 2021-03-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopCartItem" )
public class ShopCartItemController extends BaseController {

    private final IShopCartItemService iShopCartItemService;

    /**
     * 查询购物车列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopCartItem:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopCartItem shopCartItem)
    {
        startPage();
        LambdaQueryWrapper<ShopCartItem> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopCartItem.getProductName())){
            lqw.like(ShopCartItem::getProductName ,shopCartItem.getProductName());
        }
        if (StringUtils.isNotBlank(shopCartItem.getProductSubTitle())){
            lqw.like(ShopCartItem::getProductSubTitle ,shopCartItem.getProductSubTitle());
        }
        if (StringUtils.isNotBlank(shopCartItem.getProductSkuCode())){
            lqw.like(ShopCartItem::getProductSkuCode ,shopCartItem.getProductSkuCode());
        }
        if (StringUtils.isNotBlank(shopCartItem.getMemberNickname())){
            lqw.like(ShopCartItem::getMemberNickname ,shopCartItem.getMemberNickname());
        }
        if (shopCartItem.getCreateDate() != null){
            lqw.like(ShopCartItem::getCreateDate ,shopCartItem.getCreateDate());
        }
        if (shopCartItem.getModifyDate() != null){
            lqw.like(ShopCartItem::getModifyDate ,shopCartItem.getModifyDate());
        }
        if (shopCartItem.getDeleteStatus() != null){
            lqw.like(ShopCartItem::getDeleteStatus ,shopCartItem.getDeleteStatus());
        }
        if (shopCartItem.getProductCategoryId() != null){
            lqw.like(ShopCartItem::getProductCategoryId ,shopCartItem.getProductCategoryId());
        }
        if (StringUtils.isNotBlank(shopCartItem.getProductBrand())){
            lqw.like(ShopCartItem::getProductBrand ,shopCartItem.getProductBrand());
        }
        if (StringUtils.isNotBlank(shopCartItem.getProductSn())){
            lqw.like(ShopCartItem::getProductSn ,shopCartItem.getProductSn());
        }
        if (StringUtils.isNotBlank(shopCartItem.getProductAttr())){
            lqw.like(ShopCartItem::getProductAttr ,shopCartItem.getProductAttr());
        }
        List<ShopCartItem> list = iShopCartItemService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出购物车列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopCartItem:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopCartItem shopCartItem) {
        LambdaQueryWrapper<ShopCartItem> lqw = new LambdaQueryWrapper<>(shopCartItem);
        List<ShopCartItem> list = iShopCartItemService.list(lqw);
        ExcelUtil<ShopCartItem> util = new ExcelUtil<>(ShopCartItem.class);
        return util.exportExcel(list, "shopCartItem" );
    }

    /**
     * 获取购物车详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:shopCartItem:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopCartItemService.getById(id));
    }

    /**
     * 新增购物车
     */
    @PreAuthorize("@ss.hasPermi('shop:shopCartItem:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopCartItem shopCartItem) {
        return toAjax(iShopCartItemService.save(shopCartItem) ? 1 : 0);
    }

    /**
     * 修改购物车
     */
    @PreAuthorize("@ss.hasPermi('shop:shopCartItem:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopCartItem shopCartItem) {
        return toAjax(iShopCartItemService.updateById(shopCartItem) ? 1 : 0);
    }

    /**
     * 删除购物车
     */
    @PreAuthorize("@ss.hasPermi('shop:shopCartItem:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopCartItemService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 购物车详细
     */
    @PreAuthorize("@ss.hasPermi('shop:shopCartItem:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopCartItemService.getById(id));
    }
}
