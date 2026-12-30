package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopOrderDelivery;
import com.ruoyi.shop.model.ShopOrderDeliveryModel;
import com.ruoyi.shop.model.WarehouseDeliveryReportModel;
import com.ruoyi.shop.service.IShopOrderDeliveryService;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 发货Controller
 *
 * @author ruoyi
 * @date 2021-04-06
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/delivery" )
public class ShopOrderDeliveryController extends BaseController {

    private final IShopOrderDeliveryService iShopOrderDeliveryService;
    private final IShopOrderService shopOrderService;

    /**
     * 查询发货列表
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopOrderDelivery shopOrderDelivery)
    {
        startPage();
        LambdaQueryWrapper<ShopOrderDelivery> lqw = new LambdaQueryWrapper<>();
        List<ShopOrderDelivery> list = iShopOrderDeliveryService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出发货列表
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:export')" )
    @Log(title = "发货" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(WarehouseDeliveryReportModel warehouseDeliveryReportModel) {
        List<ShopOrderDeliveryModel> list = this.shopOrderService.getOrderAndDelivery(warehouseDeliveryReportModel);
        ExcelUtil<ShopOrderDeliveryModel> util = new ExcelUtil<>(ShopOrderDeliveryModel. class);
        return util.exportExcel(list, "delivery" );
    }

    /**
     * 获取发货详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderDeliveryService.getById(id));
    }

    /**
     * 新增发货
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:add')" )
    @Log(title = "发货" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopOrderDelivery shopOrderDelivery) {
        return toAjax(iShopOrderDeliveryService.save(shopOrderDelivery) ? 1 : 0);
    }

    /**
     * 修改发货
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:edit')" )
    @Log(title = "发货" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopOrderDelivery shopOrderDelivery) {
        return toAjax(iShopOrderDeliveryService.updateById(shopOrderDelivery) ? 1 : 0);
    }

    /**
     * 删除发货
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:remove')" )
    @Log(title = "发货" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopOrderDeliveryService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 发货详细
     */
    @PreAuthorize("@ss.hasPermi('system:delivery:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopOrderDeliveryService.getById(id));
    }
}
