package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopOrderWarehouseProducts;
import com.ruoyi.shop.service.IShopOrderWarehouseProductsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * ShopOrderWarehouseProductsController
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/orderWarehouseProducts" )
public class ShopOrderWarehouseProductsController extends BaseController {

    private final IShopOrderWarehouseProductsService iShopOrderWarehouseProductsService;

    /**
     * 查询ShopOrderWarehouseProducts列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderWarehouseProducts:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOrderWarehouseProducts shopOrderWarehouseProducts)
    {
        startPage();
        LambdaQueryWrapper<ShopOrderWarehouseProducts> lqw = new LambdaQueryWrapper<>();
        List<ShopOrderWarehouseProducts> list = iShopOrderWarehouseProductsService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出ShopOrderWarehouseProducts列表
     */
    @PreAuthorize("@ss.hasPermi('shop:orderWarehouseProducts:export')" )
    @Log(title = "ShopOrderWarehouseProducts" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopOrderWarehouseProducts shopOrderWarehouseProducts) {
        LambdaQueryWrapper<ShopOrderWarehouseProducts> lqw = new LambdaQueryWrapper<>(shopOrderWarehouseProducts);
        List<ShopOrderWarehouseProducts> list = iShopOrderWarehouseProductsService.list(lqw);
        ExcelUtil<ShopOrderWarehouseProducts> util = new ExcelUtil<>(ShopOrderWarehouseProducts.class);
        return util.exportExcel(list, "orderWarehouseProducts" );
    }

    /**
     * 获取ShopOrderWarehouseProducts详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:orderWarehouseProducts:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderWarehouseProductsService.getById(id));
    }

    /**
     * 新增ShopOrderWarehouseProducts
     */
    @PreAuthorize("@ss.hasPermi('shop:orderWarehouseProducts:add')" )
    @Log(title = "ShopOrderWarehouseProducts" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopOrderWarehouseProducts shopOrderWarehouseProducts) {
        return toAjax(iShopOrderWarehouseProductsService.save(shopOrderWarehouseProducts) ? 1 : 0);
    }

    /**
     * 修改ShopOrderWarehouseProducts
     */
    @PreAuthorize("@ss.hasPermi('shop:orderWarehouseProducts:edit')" )
    @Log(title = "ShopOrderWarehouseProducts" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOrderWarehouseProducts shopOrderWarehouseProducts) {
        return toAjax(iShopOrderWarehouseProductsService.updateById(shopOrderWarehouseProducts) ? 1 : 0);
    }

    /**
     * 删除ShopOrderWarehouseProducts
     */
    @PreAuthorize("@ss.hasPermi('shop:orderWarehouseProducts:remove')" )
    @Log(title = "ShopOrderWarehouseProducts" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopOrderWarehouseProductsService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * ShopOrderWarehouseProducts详细
     */
    @PreAuthorize("@ss.hasPermi('shop:orderWarehouseProducts:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderWarehouseProductsService.getById(id));
    }
}
