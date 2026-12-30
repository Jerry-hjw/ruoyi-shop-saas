package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopActivitySkuWarehouseProducts;
import com.ruoyi.shop.service.IShopActivitySkuWarehouseProductsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 精选活动关联rfid表Controller
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/activitySkuWarehouseProducts" )
public class ShopActivitySkuWarehouseProductsController extends BaseController {

    private final IShopActivitySkuWarehouseProductsService iShopActivitySkuWarehouseProductsService;

    /**
     * 查询精选活动关联rfid表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySkuWarehouseProducts:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts)
    {
        startPage();
        LambdaQueryWrapper<ShopActivitySkuWarehouseProducts> lqw = new LambdaQueryWrapper<>();
        List<ShopActivitySkuWarehouseProducts> list = iShopActivitySkuWarehouseProductsService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出精选活动关联rfid表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySkuWarehouseProducts:export')" )
    @Log(title = "精选活动关联rfid表" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts) {
        LambdaQueryWrapper<ShopActivitySkuWarehouseProducts> lqw = new LambdaQueryWrapper<>(shopActivitySkuWarehouseProducts);
        List<ShopActivitySkuWarehouseProducts> list = iShopActivitySkuWarehouseProductsService.list(lqw);
        ExcelUtil<ShopActivitySkuWarehouseProducts> util = new ExcelUtil<>(ShopActivitySkuWarehouseProducts.class);
        return util.exportExcel(list, "activitySkuWarehouseProducts" );
    }

    /**
     * 获取精选活动关联rfid表详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySkuWarehouseProducts:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopActivitySkuWarehouseProductsService.getById(id));
    }

    /**
     * 新增精选活动关联rfid表
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySkuWarehouseProducts:add')" )
    @Log(title = "精选活动关联rfid表" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts) {
        return toAjax(iShopActivitySkuWarehouseProductsService.save(shopActivitySkuWarehouseProducts) ? 1 : 0);
    }

    /**
     * 修改精选活动关联rfid表
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySkuWarehouseProducts:edit')" )
    @Log(title = "精选活动关联rfid表" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts) {
        return toAjax(iShopActivitySkuWarehouseProductsService.updateById(shopActivitySkuWarehouseProducts) ? 1 : 0);
    }

    /**
     * 删除精选活动关联rfid表
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySkuWarehouseProducts:remove')" )
    @Log(title = "精选活动关联rfid表" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopActivitySkuWarehouseProductsService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 精选活动关联rfid表详细
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySkuWarehouseProducts:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopActivitySkuWarehouseProductsService.getById(id));
    }
}
