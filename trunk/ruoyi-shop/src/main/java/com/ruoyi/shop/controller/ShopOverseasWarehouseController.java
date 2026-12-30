package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopOverseasWarehouse;
import com.ruoyi.shop.service.IShopOverseasWarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品海外仓管理Controller
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopOverseasWarehouse" )
public class ShopOverseasWarehouseController extends BaseController {

    private final IShopOverseasWarehouseService iShopOverseasWarehouseService;

    /**
     * 查询商品海外仓管理列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopOverseasWarehouse:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOverseasWarehouse shopOverseasWarehouse)
    {
        startPage();
        LambdaQueryWrapper<ShopOverseasWarehouse> lqw = new LambdaQueryWrapper<>();
        List<ShopOverseasWarehouse> list = iShopOverseasWarehouseService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品海外仓管理列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopOverseasWarehouse:export')" )
    @Log(title = "商品海外仓管理" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopOverseasWarehouse shopOverseasWarehouse) {
        LambdaQueryWrapper<ShopOverseasWarehouse> lqw = new LambdaQueryWrapper<>(shopOverseasWarehouse);
        List<ShopOverseasWarehouse> list = iShopOverseasWarehouseService.list(lqw);
        ExcelUtil<ShopOverseasWarehouse> util = new ExcelUtil<>(ShopOverseasWarehouse.class);
        return util.exportExcel(list, "shopOverseasWarehouse" );
    }

    /**
     * 获取商品海外仓管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:shopOverseasWarehouse:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOverseasWarehouseService.getById(id));
    }

    /**
     * 新增商品海外仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopOverseasWarehouse:add')" )
    @Log(title = "商品海外仓管理" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopOverseasWarehouse shopOverseasWarehouse) {
        return toAjax(iShopOverseasWarehouseService.save(shopOverseasWarehouse) ? 1 : 0);
    }

    /**
     * 修改商品海外仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopOverseasWarehouse:edit')" )
    @Log(title = "商品海外仓管理" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOverseasWarehouse shopOverseasWarehouse) {
        return toAjax(iShopOverseasWarehouseService.updateById(shopOverseasWarehouse) ? 1 : 0);
    }

    /**
     * 删除商品海外仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopOverseasWarehouse:remove')" )
    @Log(title = "商品海外仓管理" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopOverseasWarehouseService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品海外仓管理详细
     */
    @PreAuthorize("@ss.hasPermi('shop:shopOverseasWarehouse:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOverseasWarehouseService.getById(id));
    }
}
