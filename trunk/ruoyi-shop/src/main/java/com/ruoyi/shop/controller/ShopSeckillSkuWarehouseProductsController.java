package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopSeckillSkuWarehouseProducts;
import com.ruoyi.shop.service.IShopSeckillSkuWarehouseProductsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 秒杀活动关联rfid表Controller
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/seckillSkuWarehouseProducts" )
public class ShopSeckillSkuWarehouseProductsController extends BaseController {

    private final IShopSeckillSkuWarehouseProductsService iShopSeckillSkuWarehouseProductsService;

    /**
     * 查询秒杀活动关联rfid表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillSkuWarehouseProducts:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSeckillSkuWarehouseProducts shopSeckillSkuWarehouseProducts)
    {
        startPage();
        LambdaQueryWrapper<ShopSeckillSkuWarehouseProducts> lqw = new LambdaQueryWrapper<>();
        List<ShopSeckillSkuWarehouseProducts> list = iShopSeckillSkuWarehouseProductsService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出秒杀活动关联rfid表列表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillSkuWarehouseProducts:export')" )
    @Log(title = "秒杀活动关联rfid表" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopSeckillSkuWarehouseProducts shopSeckillSkuWarehouseProducts) {
        LambdaQueryWrapper<ShopSeckillSkuWarehouseProducts> lqw = new LambdaQueryWrapper<>(shopSeckillSkuWarehouseProducts);
        List<ShopSeckillSkuWarehouseProducts> list = iShopSeckillSkuWarehouseProductsService.list(lqw);
        ExcelUtil<ShopSeckillSkuWarehouseProducts> util = new ExcelUtil<>(ShopSeckillSkuWarehouseProducts.class);
        return util.exportExcel(list, "seckillSkuWarehouseProducts" );
    }

    /**
     * 获取秒杀活动关联rfid表详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillSkuWarehouseProducts:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSeckillSkuWarehouseProductsService.getById(id));
    }

    /**
     * 新增秒杀活动关联rfid表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillSkuWarehouseProducts:add')" )
    @Log(title = "秒杀活动关联rfid表" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopSeckillSkuWarehouseProducts shopSeckillSkuWarehouseProducts) {
        return toAjax(iShopSeckillSkuWarehouseProductsService.save(shopSeckillSkuWarehouseProducts) ? 1 : 0);
    }

    /**
     * 修改秒杀活动关联rfid表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillSkuWarehouseProducts:edit')" )
    @Log(title = "秒杀活动关联rfid表" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSeckillSkuWarehouseProducts shopSeckillSkuWarehouseProducts) {
        return toAjax(iShopSeckillSkuWarehouseProductsService.updateById(shopSeckillSkuWarehouseProducts) ? 1 : 0);
    }

    /**
     * 删除秒杀活动关联rfid表
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillSkuWarehouseProducts:remove')" )
    @Log(title = "秒杀活动关联rfid表" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSeckillSkuWarehouseProductsService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 秒杀活动关联rfid表详细
     */
    @PreAuthorize("@ss.hasPermi('shop:seckillSkuWarehouseProducts:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSeckillSkuWarehouseProductsService.getById(id));
    }
}
