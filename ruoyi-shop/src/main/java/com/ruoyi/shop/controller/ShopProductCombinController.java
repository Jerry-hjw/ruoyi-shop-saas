package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductCombin;
import com.ruoyi.shop.model.PurchaseOrderProductDetailModel;
import com.ruoyi.shop.model.ShopProductModel;
import com.ruoyi.shop.model.ShopProductQueryParam;
import com.ruoyi.shop.model.ShopProductResult;
import com.ruoyi.shop.service.IShopProductCombinService;
import com.ruoyi.shop.service.IShopProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 组合商品Controller
 *
 * @author ruoyi
 * @date 2021-03-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/shopProductCombin" )
public class ShopProductCombinController extends BaseController {

    private final IShopProductCombinService iShopProductCombinService;

    private final IShopProductService iShopProductService;

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult create(@RequestBody ShopProductModel model) {
        int count = iShopProductService.create(model, ProductType.COMBINPRODUCT.getCode());
        if (count > 0) {
            return AjaxResult.success(count);
        }else if(count == -1){
            return AjaxResult.error("生成商品货号重复，请更改修改商品信息后重试");
        } else {
            return AjaxResult.error();
        }
    }

    @RequestMapping(value = "/update/{id}", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult update(@PathVariable Long id, @RequestBody ShopProductModel model) {
        int count = iShopProductService.updateOne(id, model,ProductType.COMBINPRODUCT.getCode());
        if (count > 0) {
            return AjaxResult.success(count);
        }else if(count == -1){
            return AjaxResult.error("生成商品货号重复，请更改修改商品信息后重试");
        } else {
            return AjaxResult.error();
        }
    }

    /**
     * 查询组合商品列表
     */
    @GetMapping("/list")
    public AjaxResult list()
    {
        LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopProduct::getDeleteStatus,0);
        lqw.eq(ShopProduct::getProductType,ProductType.COMBINPRODUCT.getCode());
        List<ShopProduct> list = iShopProductService.list(lqw);
        return AjaxResult.success(list);
    }

    /**
     * 导出组合商品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:shopProductCombin:export')" )
    @Log(title = "组合商品" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopProductCombin shopProductCombin) {
        LambdaQueryWrapper<ShopProductCombin> lqw = new LambdaQueryWrapper<>(shopProductCombin);
        List<ShopProductCombin> list = iShopProductCombinService.list(lqw);
        ExcelUtil<ShopProductCombin> util = new ExcelUtil<>(ShopProductCombin.class);
        return util.exportExcel(list, "shopProductCombin" );
    }

    /**
     * 获取组合商品详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:shopProductCombin:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductCombinService.getById(id));
    }

    /**
     * 新增组合商品
     */
    @PreAuthorize("@ss.hasPermi('shop:shopProductCombin:add')" )
    @Log(title = "组合商品" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopProductCombin shopProductCombin) {
        return toAjax(iShopProductCombinService.save(shopProductCombin) ? 1 : 0);
    }

    /**
     * 修改组合商品
     */
    @PreAuthorize("@ss.hasPermi('shop:shopProductCombin:edit')" )
    @Log(title = "组合商品" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopProductCombin shopProductCombin) {
        return toAjax(iShopProductCombinService.updateById(shopProductCombin) ? 1 : 0);
    }

    /**
     * 删除组合商品
     */
    @PreAuthorize("@ss.hasPermi('shop:shopProductCombin:remove')" )
    @Log(title = "组合商品" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopProductCombinService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 组合商品详细
     */
    @PreAuthorize("@ss.hasPermi('shop:shopProductCombin:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductCombinService.getById(id));
    }

    /**
     * 通过商品名称,仓库ID,和商品类型获取商品列表信息
     */
    @GetMapping(value = "/getSinglProductList" )
    public TableDataInfo getSinglProductList(String name,Integer warehouseType,Integer productType,String belongWarehouse) {
        startPage();
        return iShopProductService.getSinglProductModelList(name,warehouseType,productType,belongWarehouse);
    }

    /**
     * 通过商品名称,仓库ID,和商品类型获取商品列表信息
     */
    @GetMapping(value = "/erp/getSinglProductList" )
    public TableDataInfo getErpSinglProductList(String name,Integer warehouseType,Integer productType) {
        startPage();
        return iShopProductService.getSinglProductModelList2(name,warehouseType,productType);
    }

    /**
     * 通过商品ID获取商品规格详情信息
     */
    @GetMapping(value = "/getSinglProduct/{id}" )
    public AjaxResult getSinglProduct(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopProductService.getSinglProductDetail(id));
    }

    /**
     * 通过商品ID与仓库类型获取商品规格详情信息
     */
    @PostMapping(value = "/getSinglProduct2/{id}/{warehouseType}" )
    public AjaxResult getSinglProduct2(@PathVariable("id" ) Long id, @PathVariable("warehouseType" ) Integer warehouseType) {
        return AjaxResult.success(iShopProductService.getWarehouseTypeSingleProductDetail(id, warehouseType));
    }

    /**
     * 通过 商品ID、倉庫類型 获取商品规格详情信息
     */
    @GetMapping(value = "/getWarehouseSingleProduct/{id}" )
    public AjaxResult getWarehouseSingleProduct(@PathVariable("id" ) Long id, Integer warehouseType) {
        return AjaxResult.success(iShopProductService.getWarehouseTypeSingleProductDetail(id, warehouseType));
    }

    /**
     * 编辑时获取详情
     */
    @RequestMapping(value = "/updateInfo/{id}", method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getUpdateInfo(@PathVariable Long id) {
        ShopProductResult productResult = iShopProductService.getUpdateInfo(id,ProductType.COMBINPRODUCT.getCode());
        return AjaxResult.success(productResult);
    }

    /**
     * 获取商品列表信息
     */
    @GetMapping(value = "/getProductList" )
    public TableDataInfo getProductList(ShopProductQueryParam shopProductQueryParam) {
        startPage();
        return iShopProductService.getProductModelList(shopProductQueryParam);
    }

    /**
     * 通过商品ID与仓库类型获取商品规格详情信息 采购单 商品详情页面
     */
    @PostMapping(value = "/getSinglProduct3/{id}/{warehouseType}" )
    public AjaxResult getSinglProduct3(@PathVariable("id" ) Long id, @PathVariable("warehouseType" ) Integer warehouseType) {
        return AjaxResult.success(iShopProductService.getProductDetailByProductIdAndWarehouseType(id, warehouseType));
    }

    @PostMapping(value = "/getProductInfo" )
    public AjaxResult getProductInfo(PurchaseOrderProductDetailModel queryForm) {
        return AjaxResult.success(iShopProductService.getProductInfo(queryForm));
    }

}
