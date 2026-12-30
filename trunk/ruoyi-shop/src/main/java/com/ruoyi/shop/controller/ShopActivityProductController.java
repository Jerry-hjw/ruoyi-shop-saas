package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.domain.ShopActivityProduct;
import com.ruoyi.shop.domain.ShopActivitySku;
import com.ruoyi.shop.service.IShopActivityProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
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
@RequestMapping("/shop/activityProduct" )
public class ShopActivityProductController extends BaseController {

    private final IShopActivityProductService iShopActivityProductService;

//    private final IShopActivitySkuService iShopActivitySkuService;
//
//    private final IShopProductService iShopProductService;
    /**
     * 查询精选活动产品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:activityProduct:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopActivityProduct shopActivityProduct)
    {
        startPage();
//        LambdaQueryWrapper<ShopActivityProduct> lqw = new LambdaQueryWrapper<>();
//        lqw.eq(ShopActivityProduct::getActivityId,shopActivityProduct.getActivityId());
//        List<ShopActivityProduct> shopActivityProductList = iShopActivityProductService.list(lqw);
//        List<Long> activityProductId = new ArrayList<>();
//        List<Map<String,Object>> activityProductNoSku = new ArrayList<>();
//        for (ShopActivityProduct product : shopActivityProductList){
//            ShopProduct shopProduct = iShopProductService.getById(product.getProductId());
//            if (shopProduct.getSpecType() == 0){
//                activityProductId.add(shopProduct.getId());
//            }
//        }
        List<Map<String,Object>> list = iShopActivityProductService.getActivityProductNoSku(shopActivityProduct.getActivityId(),shopActivityProduct.getName());
//        if (activityProductId.size() > 0){
//            activityProductNoSku = iShopActivityProductService.getActivityProductNoSku(shopActivityProduct.getActivityId());
//        }
//        List<Map<String,Object>> list = iShopActivityProductService.getActivityProductList(shopActivityProduct);
        return getDataTable(list);
    }

    /**
     * 导出精选活动产品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:activityProduct:export')" )
    @GetMapping("/export" )
    public AjaxResult export(ShopActivityProduct shopActivityProduct) {
        LambdaQueryWrapper<ShopActivityProduct> lqw = new LambdaQueryWrapper<>(shopActivityProduct);
        List<ShopActivityProduct> list = iShopActivityProductService.list(lqw);
        ExcelUtil<ShopActivityProduct> util = new ExcelUtil<>(ShopActivityProduct.class);
        return util.exportExcel(list, "product" );
    }

    /**
     * 获取精选活动产品详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:activityProduct:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopActivityProductService.getById(id));
    }

    /**
     * 新增精选活动产品
     */
    @PreAuthorize("@ss.hasPermi('shop:activityProduct:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopActivityProduct shopActivityProduct) {
        return toAjax(iShopActivityProductService.save(shopActivityProduct) ? 1 : 0);
    }

    /**
     * 修改精选活动产品
     */
    @PreAuthorize("@ss.hasPermi('shop:activityProduct:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopActivityProduct shopActivityProduct) {
        return toAjax(iShopActivityProductService.updateById(shopActivityProduct) ? 1 : 0);
    }

    /**
     * 删除精选活动产品
     */
    @PreAuthorize("@ss.hasPermi('shop:activityProduct:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        LambdaQueryWrapper<ShopActivitySku> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopActivitySku::getActivityProductId,Arrays.asList(ids));
        return toAjax(iShopActivityProductService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 精选活动产品详细
     */
    @PreAuthorize("@ss.hasPermi('shop:activityProduct:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopActivityProductService.getById(id));
    }
}
