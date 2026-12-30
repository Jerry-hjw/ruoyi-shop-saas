package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopDomesticWarehouse;
import com.ruoyi.shop.service.IShopDomesticWarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品国内仓管理Controller
 *
 * @author ruoyi
 * @date 2021-04-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopDomesticWarehouse" )
public class ShopDomesticWarehouseController extends BaseController {

    private final IShopDomesticWarehouseService iShopDomesticWarehouseService;

    /**
     * 查询商品国内仓管理列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopDomesticWarehouse:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopDomesticWarehouse shopDomesticWarehouse)
    {
        startPage();
        LambdaQueryWrapper<ShopDomesticWarehouse> lqw = new LambdaQueryWrapper<ShopDomesticWarehouse>();
        List<ShopDomesticWarehouse> list = iShopDomesticWarehouseService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出商品国内仓管理列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopDomesticWarehouse:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopDomesticWarehouse shopDomesticWarehouse) {
        LambdaQueryWrapper<ShopDomesticWarehouse> lqw = new LambdaQueryWrapper<ShopDomesticWarehouse>(shopDomesticWarehouse);
        List<ShopDomesticWarehouse> list = iShopDomesticWarehouseService.list(lqw);
        ExcelUtil<ShopDomesticWarehouse> util = new ExcelUtil<ShopDomesticWarehouse>(ShopDomesticWarehouse. class);
        return util.exportExcel(list, "shopDomesticWarehouse" );
    }

    /**
     * 获取商品国内仓管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:shopDomesticWarehouse:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopDomesticWarehouseService.getById(id));
    }

    /**
     * 新增商品国内仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopDomesticWarehouse:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopDomesticWarehouse shopDomesticWarehouse) {
        return toAjax(iShopDomesticWarehouseService.save(shopDomesticWarehouse) ? 1 : 0);
    }

    /**
     * 修改商品国内仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopDomesticWarehouse:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopDomesticWarehouse shopDomesticWarehouse) {
        return toAjax(iShopDomesticWarehouseService.updateById(shopDomesticWarehouse) ? 1 : 0);
    }

    /**
     * 删除商品国内仓管理
     */
    @PreAuthorize("@ss.hasPermi('shop:shopDomesticWarehouse:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopDomesticWarehouseService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 商品国内仓管理详细
     */
    @PreAuthorize("@ss.hasPermi('shop:shopDomesticWarehouse:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopDomesticWarehouseService.getById(id));
    }
}
