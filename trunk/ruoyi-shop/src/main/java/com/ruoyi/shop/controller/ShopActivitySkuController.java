package com.ruoyi.shop.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.exceptions.ApiException;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.ErpWarehouseStock;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 秒杀活动产品系列Controller
 *
 * @author ruoyi
 * @date 2021-03-11
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/activitySku" )
public class ShopActivitySkuController extends BaseController {

    private final IShopActivitySkuService iShopActivitySkuService;

    private final IShopSkuStockService iShopSkuStockService;

    private final IShopActivityProductService iShopActivityProductService;

    private final IErpInventoryService  iErpInventoryService;
//
//    private final IShopActivitySkuWarehouseService iShopActivitySkuWarehouseService;

    private final IShopProductService iShopProductService;

    private final IShopBondedWarehouseService iShopBondedWarehouseService;

    private final IShopDomesticWarehouseService iShopDomesticWarehouseService;

    private final IShopOverseasWarehouseService iShopOverseasWarehouseService;

    private final IShopProductDetailService iShopProductDetailService;


    /**
     * 查询秒杀活动产品系列列表
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySku:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopActivitySku shopActivitySku)
    {
        startPage();
        LambdaQueryWrapper<ShopActivitySku> lqw = new LambdaQueryWrapper<>();
        List<ShopActivitySku> list = iShopActivitySkuService.list(lqw);
        return getDataTable(list);
    }

    @RequestMapping(value = "/getWarehouseData",method = RequestMethod.GET)
    public TableDataInfo getWarehouseData(Long skuId,Integer warehouseType,Long productId){
//        startPage();

        List<ErpWarehouseStock> list = iShopActivitySkuService.getWarehouseDataNew(skuId, warehouseType,productId);
        //List<ErpWarehouseStock> list = iShopActivitySkuService.getWarehouseData(skuId, warehouseType,productId);


        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('shop:activitySku:list')")
    @GetMapping("/searchExistenceSku")
    public TableDataInfo searchExistenceSku(Long id){
        startPage();
        List<Map<String,Object>> list = iShopActivityProductService.getExistenceSku(id);
        for (Map<String,Object> map : list){
            ShopProduct shopProduct = iShopProductService.getById(String.valueOf(map.get("pId")));
            Integer specType = shopProduct.getSpecType();
            if (specType == 0){
                LambdaQueryWrapper<ShopProductDetail> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(ShopProductDetail::getProductId,shopProduct.getId());
                lambdaQueryWrapper.eq(ShopProductDetail::getWarehouseType,map.get("warehouseType"));
                ShopProductDetail shopProductDetail = iShopProductDetailService.getOne(lambdaQueryWrapper);
                if (StringUtils.isNotNull(shopProductDetail)){
                    map.put("price",shopProductDetail.getPrice());
                }
            }
        }
        for (Map<String,Object> map : list){
            String spData = String.valueOf(map.get("spData"));
            map.put("spData",jsonFormat(spData));
            if (map.get("skuId") == null){
                map.put("skuId",map.get("pId"));
            }
            if ((StringUtils.isNull(map.get("showPriceSkuId")) || "0".equals(String.valueOf(map.get("showPriceSkuId"))))){
                map.put("showPriceSkuStatus","0");
            }else {
                if (String.valueOf(map.get("id")).equals(String.valueOf(map.get("showPriceSkuId")))){
                    map.put("showPriceSkuStatus","1");
                }else {
                    map.put("showPriceSkuStatus","0");
                }
            }

        }
//        if (StringUtils.isNotNull(list) && list.size() > 0){
//            Long activitySkuId = Long.valueOf(String.valueOf(list.get(0).get("id")));
//            LambdaQueryWrapper<ShopActivitySkuWarehouse> lqw = new LambdaQueryWrapper<>();
//            lqw.eq(ShopActivitySkuWarehouse::getActivitySkuId,activitySkuId);
//            List<ShopActivitySkuWarehouse> shopActivitySkuWarehouses = iShopActivitySkuWarehouseService.list(lqw);
//        }
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('shop:activitySku:list')")
    @GetMapping("/searchExistenceWarehouseSku")
    public TableDataInfo searchExistenceWarehouseSku(Long id){
//        startPage();
        List<ErpWarehouseStock> list = iShopActivityProductService.getExistenceWarehouseSku(id);
        for (int i = 0; i < list.size(); i++) {
            ErpWarehouseStock erpWarehouseStock = list.get(i);
            LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
            if (erpWarehouseStock.getSkuStockId() != null) {
                lqw.eq(ErpInventory::getSkuStockId,erpWarehouseStock.getSkuStockId());
            }else {
                lqw.eq(ErpInventory::getProductId,erpWarehouseStock.getProductId());
                erpWarehouseStock.setSkuStockId(erpWarehouseStock.getProductId());
            }
            lqw.eq(ErpInventory::getWarehouseId,erpWarehouseStock.getId());
            ErpInventory erpInventory = iErpInventoryService.getOne(lqw);
            erpWarehouseStock.setStockQuantity(erpInventory.getStockQuantity());
        }
        return getDataTable(list);
    }

    @GetMapping(value = "/searchActivitySku")
    public TableDataInfo searchActivitySku(Long id, Long activityId){
        startPage();
        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopSkuStock::getProductId,id);
        List<ShopSkuStock> list = iShopSkuStockService.list(lqw);
        LambdaQueryWrapper<ShopActivityProduct> activityProductLqw = new LambdaQueryWrapper<>();
        activityProductLqw.eq(ShopActivityProduct::getProductId,id);
        activityProductLqw.eq(ShopActivityProduct::getActivityId,activityId);
        ShopActivityProduct shopActivityProduct = iShopActivityProductService.getOne(activityProductLqw);
        LambdaQueryWrapper<ShopActivitySku> activitySkuLqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotNull(shopActivityProduct)){
            activitySkuLqw.eq(ShopActivitySku::getActivityProductId,shopActivityProduct.getId());
            List<ShopActivitySku> activitySkuList = iShopActivitySkuService.list(activitySkuLqw);
            for (int i = 0; i < list.size(); i++) {
                for (int j = 0; j < activitySkuList.size(); j++) {
                    if(list.get(i).getId().equals(activitySkuList.get(j).getSkuStockId())){
                        list.remove(list.get(i));
                        i = -1;
                        break;
                    }
                }
            }
        }
        for (ShopSkuStock shopSkuStock : list){
            String spData = shopSkuStock.getSpData();
            shopSkuStock.setSpData(jsonFormat(spData));
//            shopSkuStock.setCount(0);
//            shopSkuStock.setLimitCount(0);
            shopSkuStock.setSurplusStock(0);
//            shopSkuStock.setSort(0);
        }
        return getDataTable(list);
    }
    /**
     * 导出秒杀活动产品系列列表
     */
//    @PreAuthorize("@ss.hasPermi('shop:activitySku:export')" )
//    @GetMapping("/export" )
//    public AjaxResult export(ShopSeckillActivityTimeSku shopSeckillActivityTimeSku) {
//        LambdaQueryWrapper<ShopSeckillActivityTimeSku> lqw = new LambdaQueryWrapper<ShopSeckillActivityTimeSku>(shopSeckillActivityTimeSku);
//        List<ShopSeckillActivityTimeSku> list = iShopSeckillActivityTimeSkuService.list(lqw);
//        ExcelUtil<ShopSeckillActivityTimeSku> util = new ExcelUtil<ShopSeckillActivityTimeSku>(ShopSeckillActivityTimeSku. class);
//        return util.exportExcel(list, "secondkillSku" );
//    }

    /**
     * 获取秒杀活动产品系列详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySku:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopActivitySkuService.getById(id));
    }

    /**
     * 新增秒杀活动产品系列
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySku:add')" )
    @PostMapping
    public AjaxResult add(@RequestBody ShopActivitySku shopActivitySku) {
        return toAjax(iShopActivitySkuService.save(shopActivitySku) ? 1 : 0);
    }

    @PostMapping(value = "/saveActivitySku")
    public AjaxResult saveSecondKillSku(@RequestBody List<Map<String,Object>> skuForm) {
        boolean b = iShopActivitySkuService.saveSecondKillSku(skuForm);
        return toAjax(b ? 1 : 0);
    }

    @PostMapping(value = "/editActivitySku")
    public AjaxResult editSecondKillSku(@RequestBody List<Map<String,Object>> skuForm) {
        try{
            boolean b = iShopActivitySkuService.editSecondKillSku(skuForm);
            if(b){
                return AjaxResult.success("修改成功");
            }else {
                return AjaxResult.error("修改失败");
            }
        }catch (ApiException e){
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 修改秒杀活动产品系列
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySku:edit')" )
    @PutMapping
    public AjaxResult edit(@RequestBody ShopActivitySku shopActivitySku) {
        return toAjax(iShopActivitySkuService.updateById(shopActivitySku) ? 1 : 0);
    }

    /**
     * 删除秒杀活动产品系列
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySku:remove')" )
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopActivitySkuService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 秒杀活动产品系列详细
     */
    @PreAuthorize("@ss.hasPermi('shop:activitySku:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopActivitySkuService.getById(id));
    }

    @GetMapping(value = "/searchIfHaveActivityProduct")
    public AjaxResult searchIfHaveActivityProduct(Long productId,Long activityId){
        return AjaxResult.success(iShopActivitySkuService.searchIfHaveActivityProduct(productId, activityId));
    }

    public String jsonFormat(String json){
        List<Map<String,Object>> list = (List<Map<String, Object>>) JSON.parse(json);
        String str = "";
        if ((StringUtils.isNotNull(list))){
            for (int i = 0;i < list.size();i++){
                Map<String,Object> map = list.get(i);
                String key = String.valueOf(map.get("key"));
                String value = String.valueOf(map.get("value"));
                str += key + ":" + value;
                if (i != list.size() - 1){
                    str += ",";
                }
            }
        }
        return str;
    }

    @GetMapping(value = "/searchActivityWarehouseSku")
    public TableDataInfo searchActivityWarehouseSku(Long id, Long activityId,Integer type){
        startPage();
//        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>();
//        lqw.eq(ShopSkuStock::getProductId,id);
        ShopProduct shopProduct = iShopProductService.getById(id);
        if (shopProduct.getSpecType() == 1 && shopProduct.getProductType() == 0){ //多规格
            List<ShopSkuStock> list = iShopSkuStockService.getErpInventoryStuStocks(id,type);
            LambdaQueryWrapper<ShopActivityProduct> activityProductLqw = new LambdaQueryWrapper<>();
            activityProductLqw.eq(ShopActivityProduct::getProductId,id);
            activityProductLqw.eq(ShopActivityProduct::getActivityId,activityId);
            ShopActivityProduct shopActivityProduct = iShopActivityProductService.getOne(activityProductLqw);
            LambdaQueryWrapper<ShopActivitySku> activitySkuLqw = new LambdaQueryWrapper<>();
            if (StringUtils.isNotNull(shopActivityProduct)){
                activitySkuLqw.eq(ShopActivitySku::getActivityProductId,shopActivityProduct.getId());
                List<ShopActivitySku> activitySkuList = iShopActivitySkuService.list(activitySkuLqw);
                for (int i = 0; i < list.size(); i++) {
                    Long itemId=list.get(i).getId();
                    for (ShopActivitySku shopActivitySku : activitySkuList) {
                        if (itemId.equals(shopActivitySku.getSkuStockId())) {
                            list.remove(list.get(i));
                            i = -1;
                            break;
                        }
                    }
                }
            }
            for (ShopSkuStock shopSkuStock : list){
                String spData = shopSkuStock.getSpData();
                shopSkuStock.setSpData(jsonFormat(spData));
                shopSkuStock.setSurplusStock(0);
            }
            return getDataTable(list);
        }else {  //单规格
            List<Map<String,Object>> list = new ArrayList<>();
            LambdaQueryWrapper<ShopActivityProduct> activityProductLqw = new LambdaQueryWrapper<>();
            activityProductLqw.eq(ShopActivityProduct::getProductId,id);
            activityProductLqw.eq(ShopActivityProduct::getActivityId,activityId);
            ShopActivityProduct shopActivityProduct = iShopActivityProductService.getOne(activityProductLqw);
            if (StringUtils.isNull(shopActivityProduct)){
                List<Map<String,Object>> erpProducts = iShopSkuStockService.getErpProduct(id,type);
                Map<String,Object> erpProduct = null;
                if (erpProducts != null && erpProducts.size() > 0){
                    erpProduct = erpProducts.get(0);
                }
                if (StringUtils.isNotNull(erpProduct)){
                    if (shopProduct.getProductType() == 0){
                        if (type.equals(WarehouseTypeEnum.BONDED.getCode())){
                            LambdaQueryWrapper<ShopBondedWarehouse> lqw = new LambdaQueryWrapper<>();
                            lqw.eq(ShopBondedWarehouse::getProductId,id);
                            ShopBondedWarehouse shopBondedWarehouse = iShopBondedWarehouseService.getOne(lqw);
                            if (shopBondedWarehouse != null){
                                BigDecimal price = shopBondedWarehouse.getPrice();
                                erpProduct.put("price",price);
                            }
                        } else if (type.equals(WarehouseTypeEnum.DOMESTIC.getCode())){
                            LambdaQueryWrapper<ShopDomesticWarehouse> lqw = new LambdaQueryWrapper<>();
                            lqw.eq(ShopDomesticWarehouse::getProductId,id);
                            ShopDomesticWarehouse shopDomesticWarehouse = iShopDomesticWarehouseService.getOne(lqw);
                            if (shopDomesticWarehouse != null){
                                BigDecimal price = shopDomesticWarehouse.getPrice();
                                erpProduct.put("price",price);
                            }
                        } else if (type.equals(WarehouseTypeEnum.OVERSEAS.getCode())){
                            LambdaQueryWrapper<ShopOverseasWarehouse> lqw = new LambdaQueryWrapper<>();
                            lqw.eq(ShopOverseasWarehouse::getProductId,id);
                            ShopOverseasWarehouse shopOverseasWarehouse = iShopOverseasWarehouseService.getOne(lqw);
                            if (shopOverseasWarehouse != null){
                                BigDecimal price = shopOverseasWarehouse.getPrice();
                                erpProduct.put("price",price);
                            }
                        }
                    }else {
                        erpProduct.put("price",shopProduct.getPrice());
                    }
                    erpProduct.put("surplusStock",0);
                    erpProduct.put("currentPrice",0);
                    erpProduct.put("limitCount",0);
                    erpProduct.put("sort",0);
                    list.add(erpProduct);
                }
            }
            return getDataTable(list);
        }

    }

    @RequestMapping(value = "/searchWarehouseType", method = RequestMethod.GET)
    public AjaxResult searchWarehouseType(Long productId){
        List<Map<String,Object>> warehouseType = iShopActivitySkuService.getWarehouseType(productId);
        return AjaxResult.success(warehouseType);
    }

    /**
     * 查询商品信息列表
     */
    @PreAuthorize("@ss.hasPermi('shop:product:list')")
    @GetMapping("/getProduct")
    public TableDataInfo getProduct(ShopProduct shopProduct)
    {
        startPage();
//        PageDomain pageDomain = TableSupport.buildPageRequest();
//        Integer pageNum = pageDomain.getPageNum();
//        Integer pageSize = pageDomain.getPageSize();
//        Integer start = (pageNum - 1) * pageSize;
//        Integer end = pageNum * pageSize;

        //在ShopProduct表搜出全部的商品
        LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopProduct::getDeleteStatus,0);
        lqw.eq(ShopProduct::getPublishStatus,1);
        if (StringUtils.isNotBlank(shopProduct.getName())){
            lqw.like(ShopProduct::getName ,shopProduct.getName());
        }
        lqw.orderByDesc(ShopProduct::getCreateTime);
//        lqw.eq(ShopProduct::getProductType,0);
        List<ShopProduct> list = iShopProductService.list(lqw);
//        List<ShopProduct> data = new ArrayList<>();
//
//
//        for (ShopProduct product : list){
//            boolean b = false;
//            LambdaQueryWrapper<ShopProductDetail> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//            lambdaQueryWrapper.eq(ShopProductDetail::getProductId,product.getId());
//            List<ShopProductDetail> shopProductDetails = iShopProductDetailService.list(lambdaQueryWrapper);
//            for (ShopProductDetail detail : shopProductDetails){
//                if (detail.getStatus() == 1 && detail.getDeleteStatus() == 0){
//                    b = true;
//                    break;
//                }
//            }
//            if (b){
//                if (product.getSpecType() == 1){
//                    List<ShopSkuStock> shopSkuStocks = iShopSkuStockService.getErpInventoryStuStocks(product.getId());
//                    List<Map<String,Object>> warehouseType = iShopActivitySkuService.getWarehouseType(product.getId());
//                    if (StringUtils.isNotNull(warehouseType) && warehouseType.size() > 0 && shopSkuStocks != null && shopSkuStocks.size() > 0){
//                        if (product.getProductType() == 0){
//                            data.add(product);
//                        }
//                    }
//                }else {
//                    LambdaQueryWrapper<ErpInventory> wrapper = new LambdaQueryWrapper<>();
//                    wrapper.eq(ErpInventory::getProductId,product.getId());
//                    List<ErpInventory> erpInventories = iErpInventoryService.list(wrapper);
//                    List<Map<String,Object>> warehouseType = iShopActivitySkuService.getWarehouseType(product.getId());
//                    if (StringUtils.isNotNull(warehouseType) && warehouseType.size() > 0 && erpInventories != null && erpInventories.size() > 0){
//                        if (product.getProductType() == 0){
//                            data.add(product);
//                        }
//                    }
//                }
//
//            }
//        }
//        if (end > data.size()){
//            end = data.size();
//        }
//        TableDataInfo rspData = getDataTable(data.subList(start,end));
//        rspData.setTotal(data.size());
        return getDataTable(list);
    }

    /**
     * 查询商品信息列表
     */
    @PreAuthorize("@ss.hasPermi('shop:product:list')")
    @RequestMapping(value = "/getProductDetail",method = RequestMethod.GET)
    public AjaxResult getProductDetail(Long id) {
        //在ShopProduct表搜出全部的商品
        ShopProduct product = iShopProductService.getById(id);
        boolean b = false;
        LambdaQueryWrapper<ShopProductDetail> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ShopProductDetail::getProductId,product.getId());
        List<ShopProductDetail> shopProductDetails = iShopProductDetailService.list(lambdaQueryWrapper);
        for (ShopProductDetail detail : shopProductDetails){
            if (detail.getStatus() == 1 && detail.getDeleteStatus() == 0){
                b = true;
                break;
            }
        }
        if (!b){
            return AjaxResult.error("该商品在仓库没有上架！");
        }
        List<Map<String,Object>> warehouseType = iShopActivitySkuService.getWarehouseType(product.getId());
        if (product.getSpecType() == 1){
            List<ShopSkuStock> shopSkuStocks = iShopSkuStockService.getErpInventoryStuStocks(product.getId());
            if (StringUtils.isNotNull(warehouseType) && warehouseType.size() > 0 && shopSkuStocks != null && shopSkuStocks.size() > 0){
//                if (product.getProductType() != 0){
//                    return AjaxResult.error("套装不能添加");
//                }
            }else {
                return AjaxResult.error("该商品在仓库没有库存");
            }
        }else {
            LambdaQueryWrapper<ErpInventory> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ErpInventory::getProductId,product.getId());
            List<ErpInventory> erpInventories = iErpInventoryService.list(wrapper);
            if (StringUtils.isNotNull(warehouseType) && warehouseType.size() > 0 && erpInventories != null && erpInventories.size() > 0){
//                if (product.getProductType() != 0){
//                    return AjaxResult.error("套装不能添加");
//                }
            }else {
                return AjaxResult.error("该商品在仓库没有库存");
            }
        }
        return AjaxResult.success("success");
    }

}
