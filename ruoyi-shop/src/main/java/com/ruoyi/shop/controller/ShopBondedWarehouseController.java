package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopBondedWarehouse;
import com.ruoyi.shop.service.IShopBondedWarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品保税仓管理Controller
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopBondedWarehouse" )
public class ShopBondedWarehouseController extends BaseController {

    private final IShopBondedWarehouseService iShopBondedWarehouseService;

    /**
     * 查询商品保税仓管理列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopBondedWarehouse:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopBondedWarehouse shopBondedWarehouse)
    {
        startPage();
        LambdaQueryWrapper<ShopBondedWarehouse> lqw = new LambdaQueryWrapper<>();
        List<ShopBondedWarehouse> list = iShopBondedWarehouseService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品保税仓管理列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopBondedWarehouse:export')" )
    @Log(title = "商品保税仓管理" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopBondedWarehouse shopBondedWarehouse) {
        LambdaQueryWrapper<ShopBondedWarehouse> lqw = new LambdaQueryWrapper<>(shopBondedWarehouse);
        List<ShopBondedWarehouse> list = iShopBondedWarehouseService.list(lqw);
        ExcelUtil<ShopBondedWarehouse> util = new ExcelUtil<>(ShopBondedWarehouse.class);
        return util.exportExcel(list, "shopBondedWarehouse" );
    }

    /**
     * 获取商品保税仓管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:shopBondedWarehouse:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopBondedWarehouseService.getById(id));
    }

    /**
     * 新增商品保税仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopBondedWarehouse:add')" )
    @Log(title = "商品保税仓管理" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopBondedWarehouse shopBondedWarehouse) {
        return toAjax(iShopBondedWarehouseService.save(shopBondedWarehouse) ? 1 : 0);
    }

    /**
     * 修改商品保税仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopBondedWarehouse:edit')" )
    @Log(title = "商品保税仓管理" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopBondedWarehouse shopBondedWarehouse) {
        return toAjax(iShopBondedWarehouseService.updateById(shopBondedWarehouse) ? 1 : 0);
    }

    /**
     * 删除商品保税仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopBondedWarehouse:remove')" )
    @Log(title = "商品保税仓管理" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopBondedWarehouseService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品保税仓管理详细
     */
    @PreAuthorize("@ss.hasPermi('shop:shopBondedWarehouse:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopBondedWarehouseService.getById(id));
    }
}
