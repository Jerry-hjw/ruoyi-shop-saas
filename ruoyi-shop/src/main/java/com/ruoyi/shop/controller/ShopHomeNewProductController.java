package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 新鲜好物Controller
 *
 * @author ruoyi
 * @date 2021-03-02
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/home/newProduct" )
public class ShopHomeNewProductController extends BaseController {

    private final IShopHomeNewProductService iShopHomeNewProductService;

    private final IShopProductService iShopProductService;

    private final IShopBondedWarehouseService iShopBondedWarehouseService;

    private final IShopDomesticWarehouseService iShopDomesticWarehouseService;

    private final IShopOverseasWarehouseService iShopOverseasWarehouseService;

//    private final IShopProductDetailService iShopProductDetailService;

    /**
     * 查询新鲜好物列表
     */
    @PreAuthorize("@ss.hasPermi('shop:newProduct:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopHomeNewProduct shopHomeNewProduct)
    {
        startPage();
        LambdaQueryWrapper<ShopHomeNewProduct> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopHomeNewProduct.getProductName())){
            lqw.like(ShopHomeNewProduct::getProductName ,shopHomeNewProduct.getProductName());
        }
        if (shopHomeNewProduct.getRecommendStatus() != null){
            lqw.eq(ShopHomeNewProduct::getRecommendStatus ,shopHomeNewProduct.getRecommendStatus());
        }
        if (shopHomeNewProduct.getSort() != null){
            lqw.eq(ShopHomeNewProduct::getSort ,shopHomeNewProduct.getSort());
        }
        if (shopHomeNewProduct.getWarehouseType() != null){
            lqw.eq(ShopHomeNewProduct::getWarehouseType,shopHomeNewProduct.getWarehouseType());
        }
        lqw.orderByDesc(true,ShopHomeNewProduct::getSort);
        List<ShopHomeNewProduct> list = iShopHomeNewProductService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询人气推荐商品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:recommend:list')")
    @GetMapping("/selseList")
    public TableDataInfo selseList(ShopProduct shopProduct)
    {
//        List<ShopHomeNewProduct> newProducts = iShopHomeNewProductService.getRecommendNewProduct();
//        List<ShopProduct> data = new ArrayList<>();
        startPage();
//        PageDomain pageDomain = TableSupport.buildPageRequest();
//        Integer pageNum = pageDomain.getPageNum();
//        Integer pageSize = pageDomain.getPageSize();
//        LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<ShopProduct>();
//        if (StringUtils.isNotBlank(shopProduct.getName())){
//            lqw.like(ShopProduct::getName ,shopProduct.getName());
//        }
//        lqw.eq(ShopProduct::getDeleteStatus,0);
        List<ShopProduct> list = iShopProductService.getShopProductDetail(shopProduct.getName());
//        if (!listId.isEmpty()){
//            lqw.notIn(ShopProduct::getId,listId);
//        }
//        for (ShopProduct p : list){
//            String belongWarehouse = p.getBelongWarehouse();
//            if (StringUtils.isNotNull(belongWarehouse)){
//                String[] warehouse = belongWarehouse.split(",");
//                LambdaQueryWrapper<ShopHomeNewProduct> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//                lambdaQueryWrapper.eq(ShopHomeNewProduct::getProductId,p.getId());
//                List<ShopHomeNewProduct> shopHomeNewProductList = iShopHomeNewProductService.list(lambdaQueryWrapper);
//                if (StringUtils.isNull(shopHomeNewProductList) || shopHomeNewProductList.size() == 0 || shopHomeNewProductList.size() < warehouse.length){
//                    data.add(p);
//                }
//            }else {
//                data.add(p);
//            }
//        }
//        TableDataInfo tableDataInfo = null;
//        if (StringUtils.isNotNull(pageNum) && StringUtils.isNotNull(pageSize)){
//            Integer from = (pageNum - 1) * pageSize;
//            if (data.size() >= pageNum * pageSize){
//                tableDataInfo = getDataTable(data.subList(from,from + pageSize));
//            }else {
//                tableDataInfo = getDataTable(data.subList(from,data.size()));
//            }
//
//            tableDataInfo.setTotal(data.size());
//        }
        return getDataTable(list);
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult create(@RequestBody List<ShopHomeNewProduct> homeBrandList) {
        int count = iShopHomeNewProductService.create(homeBrandList);
        if (count > 0) {
            return AjaxResult.success(count);
        }
        return AjaxResult.error();
    }

    @RequestMapping(value = "/update/sort/{id}", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateSort(@PathVariable Long id, Integer sort) {
        boolean re = iShopHomeNewProductService.updateSort(id, sort);
        if (re) {
            return AjaxResult.success(re);
        }
        return AjaxResult.error();
    }

    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult delete(@RequestParam("ids") List<Long> ids) {
        boolean re = iShopHomeNewProductService.removeByIds(ids);
        if (re) {
            return AjaxResult.success(re);
        }
        return AjaxResult.error();
    }

    /**
     * 批量导入商品列表
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:export')" )
    @Log(title = "批量添加新品推荐商品" , businessType = BusinessType.EXPORT)
    @PostMapping("/createProduct")
    public AjaxResult createProduct(@RequestBody List<ShopHomeNewProduct> shopHomeNewProductList) {
        for (ShopHomeNewProduct shopHomeNewProduct:shopHomeNewProductList) {
            shopHomeNewProduct.setSort(0);
            shopHomeNewProduct.setRecommendStatus(1);
            ShopProduct shopProduct = iShopProductService.getById(shopHomeNewProduct.getProductId());
            Integer warehouseType = shopHomeNewProduct.getWarehouseType();
            if(shopProduct.getProductType() == 0){
                if (warehouseType.equals(WarehouseTypeEnum.BONDED.getCode())){
                    LambdaQueryWrapper<ShopBondedWarehouse> lqw = new LambdaQueryWrapper<>();
                    lqw.eq(ShopBondedWarehouse::getProductId,shopHomeNewProduct.getProductId());
                    ShopBondedWarehouse shopBondedWarehouse = iShopBondedWarehouseService.getOne(lqw);
                    BigDecimal price = shopBondedWarehouse.getPrice();
                    BigDecimal originalPrice = shopBondedWarehouse.getOriginalPrice();
                    shopHomeNewProduct.setPrice(price);
                    shopHomeNewProduct.setOriginalPrice(originalPrice);
                }
                if (warehouseType.equals(WarehouseTypeEnum.DOMESTIC.getCode())){
                    LambdaQueryWrapper<ShopDomesticWarehouse> lqw = new LambdaQueryWrapper<>();
                    lqw.eq(ShopDomesticWarehouse::getProductId,shopHomeNewProduct.getProductId());
                    ShopDomesticWarehouse shopDomesticWarehouse = iShopDomesticWarehouseService.getOne(lqw);
                    BigDecimal price = shopDomesticWarehouse.getPrice();
                    BigDecimal originalPrice = shopDomesticWarehouse.getOriginalPrice();
                    shopHomeNewProduct.setPrice(price);
                    shopHomeNewProduct.setOriginalPrice(originalPrice);
                }
                if (warehouseType.equals(WarehouseTypeEnum.OVERSEAS.getCode())){
                    LambdaQueryWrapper<ShopOverseasWarehouse> lqw = new LambdaQueryWrapper<>();
                    lqw.eq(ShopOverseasWarehouse::getProductId,shopHomeNewProduct.getProductId());
                    ShopOverseasWarehouse shopOverseasWarehouse = iShopOverseasWarehouseService.getOne(lqw);
                    BigDecimal price = shopOverseasWarehouse.getPrice();
                    BigDecimal originalPrice = shopOverseasWarehouse.getOriginalPrice();
                    shopHomeNewProduct.setPrice(price);
                    shopHomeNewProduct.setOriginalPrice(originalPrice);
                }
            }else {
                shopHomeNewProduct.setPrice(shopProduct.getPrice());
                shopHomeNewProduct.setOriginalPrice(shopProduct.getOriginalPrice());
            }
        }
        return toAjax(iShopHomeNewProductService.saveOrUpdateBatch(shopHomeNewProductList) ? 1 : 0);
    }


    @RequestMapping(value = "/update/recommendStatus", method = RequestMethod.POST)
    @ResponseBody
    public AjaxResult updateRecommendStatus(@RequestParam("ids") List<Long> ids,@RequestParam Integer recommendStatus) {
        int count = iShopHomeNewProductService.updateRecommendStatus(ids, recommendStatus);
        if (count > 0) {
            return AjaxResult.success(count);
        }
        return AjaxResult.error();
    }

    @RequestMapping(value = "/get/warehouseType",method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getWarehouseType(Long productId){
        ShopProduct shopProduct = iShopProductService.getById(productId);
        String warehouseType = shopProduct.getBelongWarehouse();
        List<Map<String,Object>> type = new ArrayList<>();
        if (StringUtils.isNotNull(warehouseType)){
            String[] strings = warehouseType.split(",");
            List<Integer> integerList = new ArrayList<>();
            for (String s : strings){
                integerList.add(Integer.valueOf(s));
            }
            LambdaQueryWrapper<ShopHomeNewProduct> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(ShopHomeNewProduct::getProductId,productId);
            List<ShopHomeNewProduct> shopHomeNewProductList = iShopHomeNewProductService.list(lambdaQueryWrapper);
            for (ShopHomeNewProduct shopHomeNewProduct : shopHomeNewProductList){
                for (int i = 0; i < integerList.size(); i++) {
                    if (shopHomeNewProduct.getWarehouseType().equals(integerList.get(i))){
                        integerList.remove(integerList.get(i));
                        break;
                    }
                }
            }
            for (Integer s :integerList){
                if (0 == s){
                    Map<String,Object> map = new HashMap<>();
                    map.put("label","保税仓");
                    map.put("type",0);
                    type.add(map);
                }
                if (1 == s){
                    Map<String,Object> map = new HashMap<>();
                    map.put("label","国内仓");
                    map.put("type",1);
                    type.add(map);
                }
                if (2 == s){
                    Map<String,Object> map = new HashMap<>();
                    map.put("label","海外仓");
                    map.put("type",2);
                    type.add(map);
                }
            }
        }
        return AjaxResult.success(type);
    }
}
