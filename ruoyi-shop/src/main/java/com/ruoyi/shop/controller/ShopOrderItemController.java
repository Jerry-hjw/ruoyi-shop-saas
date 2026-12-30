package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopOrderItem;
import com.ruoyi.shop.service.IShopOrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 订单中所包含的商品Controller
 *
 * @author ruoyi
 * @date 2021-02-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/orderItem" )
public class ShopOrderItemController extends BaseController {

    private final IShopOrderItemService iShopOrderItemService;

    /**
     * 查询订单中所包含的商品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderItem:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOrderItem shopOrderItem)
    {
        startPage();
        LambdaQueryWrapper<ShopOrderItem> lqw = new LambdaQueryWrapper<ShopOrderItem>();
        if (StringUtils.isNotBlank(shopOrderItem.getProductName())){
            lqw.like(ShopOrderItem::getProductName ,shopOrderItem.getProductName());
        }
        if (StringUtils.isNotBlank(shopOrderItem.getProductBrand())){
            lqw.like(ShopOrderItem::getProductBrand ,shopOrderItem.getProductBrand());
        }
        if (StringUtils.isNotBlank(shopOrderItem.getProductSn())){
            lqw.like(ShopOrderItem::getProductSn ,shopOrderItem.getProductSn());
        }
        if (shopOrderItem.getProductPrice() != null){
            lqw.like(ShopOrderItem::getProductPrice ,shopOrderItem.getProductPrice());
        }
        if (shopOrderItem.getProductQuantity() != null){
            lqw.like(ShopOrderItem::getProductQuantity ,shopOrderItem.getProductQuantity());
        }
        if (shopOrderItem.getProductSkuId() != null){
            lqw.like(ShopOrderItem::getProductSkuId ,shopOrderItem.getProductSkuId());
        }
        if (StringUtils.isNotBlank(shopOrderItem.getProductSkuCode())){
            lqw.like(ShopOrderItem::getProductSkuCode ,shopOrderItem.getProductSkuCode());
        }
        if (shopOrderItem.getProductCategoryId() != null){
            lqw.like(ShopOrderItem::getProductCategoryId ,shopOrderItem.getProductCategoryId());
        }
        if (StringUtils.isNotBlank(shopOrderItem.getPromotionName())){
            lqw.like(ShopOrderItem::getPromotionName ,shopOrderItem.getPromotionName());
        }
        if (shopOrderItem.getPromotionAmount() != null){
            lqw.like(ShopOrderItem::getPromotionAmount ,shopOrderItem.getPromotionAmount());
        }
        if (shopOrderItem.getCouponAmount() != null){
            lqw.like(ShopOrderItem::getCouponAmount ,shopOrderItem.getCouponAmount());
        }
        if (shopOrderItem.getIntegrationAmount() != null){
            lqw.like(ShopOrderItem::getIntegrationAmount ,shopOrderItem.getIntegrationAmount());
        }
        if (shopOrderItem.getRealAmount() != null){
            lqw.like(ShopOrderItem::getRealAmount ,shopOrderItem.getRealAmount());
        }
        if (shopOrderItem.getGiftIntegration() != null){
            lqw.like(ShopOrderItem::getGiftIntegration ,shopOrderItem.getGiftIntegration());
        }
        if (shopOrderItem.getGiftGrowth() != null){
            lqw.like(ShopOrderItem::getGiftGrowth ,shopOrderItem.getGiftGrowth());
        }
        if (StringUtils.isNotBlank(shopOrderItem.getProductAttr())){
            lqw.like(ShopOrderItem::getProductAttr ,shopOrderItem.getProductAttr());
        }
        List<ShopOrderItem> list = iShopOrderItemService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出订单中所包含的商品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderItem:export')" )
    @Log(title = "订单中所包含的商品" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopOrderItem shopOrderItem) {
        LambdaQueryWrapper<ShopOrderItem> lqw = new LambdaQueryWrapper<ShopOrderItem>(shopOrderItem);
        List<ShopOrderItem> list = iShopOrderItemService.list(lqw);
        ExcelUtil<ShopOrderItem> util = new ExcelUtil<ShopOrderItem>(ShopOrderItem. class);
        return util.exportExcel(list, "orderItem" );
    }

    /**
     * 获取订单中所包含的商品详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:orderItem:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderItemService.getById(id));
    }

    /**
     * 新增订单中所包含的商品
     */
    @PreAuthorize("@ss.hasPermi('shop:orderItem:add')" )
    @Log(title = "订单中所包含的商品" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopOrderItem shopOrderItem) {
        return toAjax(iShopOrderItemService.save(shopOrderItem) ? 1 : 0);
    }

    /**
     * 修改订单中所包含的商品
     */
    @PreAuthorize("@ss.hasPermi('shop:orderItem:edit')" )
    @Log(title = "订单中所包含的商品" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOrderItem shopOrderItem) {
        return toAjax(iShopOrderItemService.updateById(shopOrderItem) ? 1 : 0);
    }

    /**
     * 删除订单中所包含的商品
     */
    @PreAuthorize("@ss.hasPermi('shop:orderItem:remove')" )
    @Log(title = "订单中所包含的商品" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopOrderItemService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 订单中所包含的商品详细
     */
    @PreAuthorize("@ss.hasPermi('shop:orderItem:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderItemService.getById(id));
    }
}
