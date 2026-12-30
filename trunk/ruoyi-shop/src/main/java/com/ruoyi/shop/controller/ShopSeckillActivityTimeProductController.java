package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopSeckillActivityTimeProduct;
import com.ruoyi.shop.service.IShopSeckillActivityTimeProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品Controller
 *
 * @author ruoyi
 * @date 2021-03-10
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/secondkillProduct" )
public class ShopSeckillActivityTimeProductController extends BaseController {

    private final IShopSeckillActivityTimeProductService iShopSeckillActivityTimeProductService;

    /**
     * 查询秒杀活动产品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillProduct:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct)
    {
        startPage();
//        List<Map<String,Object>> list = iShopSeckillActivityTimeProductService.getSeckillActivityTimeProduct(shopSeckillActivityTimeProduct);
        List<Map<String,Object>> list = iShopSeckillActivityTimeProductService.getSeckillActivityTimeProductNoSku(shopSeckillActivityTimeProduct.getSeckillTimeId(),shopSeckillActivityTimeProduct.getName());
        list.removeAll(Collections.singleton(null));
        return getDataTable(list);
    }

    /**
     * 导出秒杀活动产品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillProduct:export')" )
    @Log(title = "秒杀活动产品" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct) {
        LambdaQueryWrapper<ShopSeckillActivityTimeProduct> lqw = new LambdaQueryWrapper<>(shopSeckillActivityTimeProduct);
        List<ShopSeckillActivityTimeProduct> list = iShopSeckillActivityTimeProductService.list(lqw);
        ExcelUtil<ShopSeckillActivityTimeProduct> util = new ExcelUtil<>(ShopSeckillActivityTimeProduct.class);
        return util.exportExcel(list, "product" );
    }

    /**
     * 获取秒杀活动产品详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillProduct:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSeckillActivityTimeProductService.getById(id));
    }

    /**
     * 新增秒杀活动产品
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillProduct:add')" )
    @Log(title = "秒杀活动产品" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct) {
        return toAjax(iShopSeckillActivityTimeProductService.save(shopSeckillActivityTimeProduct) ? 1 : 0);
    }

    /**
     * 修改秒杀活动产品
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillProduct:edit')" )
    @Log(title = "秒杀活动产品" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct) {
        return toAjax(iShopSeckillActivityTimeProductService.updateById(shopSeckillActivityTimeProduct) ? 1 : 0);
    }

    /**
     * 删除秒杀活动产品
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillProduct:remove')" )
    @Log(title = "秒杀活动产品" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSeckillActivityTimeProductService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 秒杀活动产品详细
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillProduct:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSeckillActivityTimeProductService.getById(id));
    }

}
