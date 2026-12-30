package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopPortionReturnProduct;
import com.ruoyi.shop.service.IShopPortionReturnProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 退货商品Controller
 *
 * @author ruoyi
 * @date 2021-04-07
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/product" )
public class ShopPortionReturnProductController extends BaseController {

    private final IShopPortionReturnProductService iShopPortionReturnProductService;

    /**
     * 查询退货商品列表
     */
    @PreAuthorize("@ss.hasPermi('system:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopPortionReturnProduct shopPortionReturnProduct)
    {
        startPage();
        LambdaQueryWrapper<ShopPortionReturnProduct> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopPortionReturnProduct.getProductName())){
            lqw.like(ShopPortionReturnProduct::getProductName ,shopPortionReturnProduct.getProductName());
        }
        if (StringUtils.isNotBlank(shopPortionReturnProduct.getProductBrand())){
            lqw.like(ShopPortionReturnProduct::getProductBrand ,shopPortionReturnProduct.getProductBrand());
        }
        if (StringUtils.isNotBlank(shopPortionReturnProduct.getProductAttr())){
            lqw.like(ShopPortionReturnProduct::getProductAttr ,shopPortionReturnProduct.getProductAttr());
        }
        if (shopPortionReturnProduct.getProductCount() != null){
            lqw.like(ShopPortionReturnProduct::getProductCount ,shopPortionReturnProduct.getProductCount());
        }
        if (shopPortionReturnProduct.getProductPrice() != null){
            lqw.like(ShopPortionReturnProduct::getProductPrice ,shopPortionReturnProduct.getProductPrice());
        }
        if (shopPortionReturnProduct.getProductRealPrice() != null){
            lqw.like(ShopPortionReturnProduct::getProductRealPrice ,shopPortionReturnProduct.getProductRealPrice());
        }
        List<ShopPortionReturnProduct> list = iShopPortionReturnProductService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出退货商品列表
     */
    @PreAuthorize("@ss.hasPermi('system:product:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopPortionReturnProduct shopPortionReturnProduct) {
        LambdaQueryWrapper<ShopPortionReturnProduct> lqw = new LambdaQueryWrapper<>(shopPortionReturnProduct);
        List<ShopPortionReturnProduct> list = iShopPortionReturnProductService.list(lqw);
        ExcelUtil<ShopPortionReturnProduct> util = new ExcelUtil<>(ShopPortionReturnProduct.class);
        return util.exportExcel(list, "product" );
    }

    /**
     * 获取退货商品详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:product:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopPortionReturnProductService.getById(id));
    }

    /**
     * 新增退货商品
     */
    @PreAuthorize("@ss.hasPermi('system:product:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopPortionReturnProduct shopPortionReturnProduct) {
        return toAjax(iShopPortionReturnProductService.save(shopPortionReturnProduct) ? 1 : 0);
    }

    /**
     * 修改退货商品
     */
    @PreAuthorize("@ss.hasPermi('system:product:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopPortionReturnProduct shopPortionReturnProduct) {
        return toAjax(iShopPortionReturnProductService.updateById(shopPortionReturnProduct) ? 1 : 0);
    }

    /**
     * 删除退货商品
     */
    @PreAuthorize("@ss.hasPermi('system:product:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopPortionReturnProductService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 退货商品详细
     */
    @PreAuthorize("@ss.hasPermi('system:product:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopPortionReturnProductService.getById(id));
    }
}
