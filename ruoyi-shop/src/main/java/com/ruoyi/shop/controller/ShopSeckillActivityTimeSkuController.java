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
import com.ruoyi.common.utils.poi.ExcelUtil;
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
import java.util.*;

/**
 * 秒杀活动产品系列Controller
 *
 * @author ruoyi
 * @date 2021-03-11
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/secondkillSku" )
public class ShopSeckillActivityTimeSkuController extends BaseController {

    private final IShopSeckillActivityTimeSkuService iShopSeckillActivityTimeSkuService;

    private final IShopSkuStockService iShopSkuStockService;

    private final IShopSeckillActivityTimeProductService iShopSeckillActivityTimeProductService;

    private final IErpInventoryService iErpInventoryService;

    private final IShopProductService iShopProductService;

    private final IShopDomesticWarehouseService iShopDomesticWarehouseService;

    private final IShopOverseasWarehouseService iShopOverseasWarehouseService;

    private final IShopProductDetailService iShopProductDetailService;

    private final IShopBondedWarehouseService iShopBondedWarehouseService;
    /**
     * 查询秒杀活动产品系列列表
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopSeckillActivityTimeSku shopSeckillActivityTimeSku)
    {
        startPage();
        LambdaQueryWrapper<ShopSeckillActivityTimeSku> lqw = new LambdaQueryWrapper<>();
        List<ShopSeckillActivityTimeSku> list = iShopSeckillActivityTimeSkuService.list(lqw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:list')")
    @GetMapping("/searchExistenceSku")
    public TableDataInfo searchExistenceSku(Long id){
        startPage();
        List<Map<String,Object>> list = iShopSeckillActivityTimeProductService.getExistenceSku(id);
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
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:list')")
    @GetMapping("/searchExistenceWarehouseSecondkillSku")
    public TableDataInfo searchExistenceWarehouseSecondkillSku(Long id){
        List<ErpWarehouseStock> list = iShopSeckillActivityTimeProductService.getExistenceWarehouseSku(id);
        for (ErpWarehouseStock erpWarehouseStock : list) {
            LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
            if (erpWarehouseStock.getSkuStockId() != null) {
                lqw.eq(ErpInventory::getSkuStockId, erpWarehouseStock.getSkuStockId());
            } else {
                lqw.eq(ErpInventory::getProductId, erpWarehouseStock.getProductId());
                erpWarehouseStock.setSkuStockId(erpWarehouseStock.getProductId());
            }
            lqw.eq(ErpInventory::getWarehouseId, erpWarehouseStock.getId());
            ErpInventory erpInventory = iErpInventoryService.getOne(lqw);
            erpWarehouseStock.setStockQuantity(erpInventory.getStockQuantity());
        }
        return getDataTable(list);
    }


    @GetMapping(value = "/searchSecondkillSku")
    public TableDataInfo searchSecondkillSku(Long id,Long seckillTimeId){
        startPage();
        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopSkuStock::getProductId,id);
        List<ShopSkuStock> list = iShopSkuStockService.list(lqw);
        LambdaQueryWrapper<ShopSeckillActivityTimeProduct> seckillProductLqw = new LambdaQueryWrapper<>();
        seckillProductLqw.eq(ShopSeckillActivityTimeProduct::getProductId,id);
        seckillProductLqw.eq(ShopSeckillActivityTimeProduct::getSeckillTimeId,seckillTimeId);
        ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct = iShopSeckillActivityTimeProductService.getOne(seckillProductLqw);
        LambdaQueryWrapper<ShopSeckillActivityTimeSku> seckillSkuLqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotNull(shopSeckillActivityTimeProduct)){
            seckillSkuLqw.eq(ShopSeckillActivityTimeSku::getSeckillTimeProductId,shopSeckillActivityTimeProduct.getId());
            List<ShopSeckillActivityTimeSku> seckillSkuList = iShopSeckillActivityTimeSkuService.list(seckillSkuLqw);
            for (int i = 0; i < list.size(); i++) {
                for (ShopSeckillActivityTimeSku shopSeckillActivityTimeSku : seckillSkuList) {
                    if (list.get(i).getId().equals(shopSeckillActivityTimeSku.getSkuStockId())) {
                        list.remove(list.get(i));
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

    }
    /**
     * 导出秒杀活动产品系列列表
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:export')" )
    @Log(title = "秒杀活动产品系列" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopSeckillActivityTimeSku shopSeckillActivityTimeSku) {
        LambdaQueryWrapper<ShopSeckillActivityTimeSku> lqw = new LambdaQueryWrapper<>(shopSeckillActivityTimeSku);
        List<ShopSeckillActivityTimeSku> list = iShopSeckillActivityTimeSkuService.list(lqw);
        ExcelUtil<ShopSeckillActivityTimeSku> util = new ExcelUtil<>(ShopSeckillActivityTimeSku.class);
        return util.exportExcel(list, "secondkillSku" );
    }

    /**
     * 获取秒杀活动产品系列详细信息
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSeckillActivityTimeSkuService.getById(id));
    }

    /**
     * 新增秒杀活动产品系列
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:add')" )
    @Log(title = "秒杀活动产品系列" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopSeckillActivityTimeSku shopSeckillActivityTimeSku) {
        return toAjax(iShopSeckillActivityTimeSkuService.save(shopSeckillActivityTimeSku) ? 1 : 0);
    }

    @PostMapping(value = "/saveSecondKillSku")
    public AjaxResult saveSecondKillSku(@RequestBody List<Map<String,Object>> skuForm) {
        boolean b = iShopSeckillActivityTimeSkuService.saveSecondKillSku(skuForm);
        return toAjax(b ? 1 : 0);
    }

    @PostMapping(value = "/editSecondKillSku")
    public AjaxResult editSecondKillSku(@RequestBody List<Map<String,Object>> skuForm) {
        try{
            boolean b = iShopSeckillActivityTimeSkuService.editSecondKillSku(skuForm);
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
    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:edit')" )
    @Log(title = "秒杀活动产品系列" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopSeckillActivityTimeSku shopSeckillActivityTimeSku) {
        return toAjax(iShopSeckillActivityTimeSkuService.updateById(shopSeckillActivityTimeSku) ? 1 : 0);
    }

    /**
     * 删除秒杀活动产品系列
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:remove')" )
    @Log(title = "秒杀活动产品系列" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopSeckillActivityTimeSkuService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 秒杀活动产品系列详细
     */
    @PreAuthorize("@ss.hasPermi('shop:secondkillSku:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopSeckillActivityTimeSkuService.getById(id));
    }

    @GetMapping(value = "/searchIfHaveSecondkillProduct")
    public AjaxResult searchIfHaveSecondkillProduct(Long productId,Long seckillTimeId){
        return AjaxResult.success(iShopSeckillActivityTimeSkuService.searchIfHaveSecondkillProduct(productId, seckillTimeId));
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

    @RequestMapping(value = "/searchSecondkillActivityWarehouseSku",method = RequestMethod.GET)
    public TableDataInfo searchSecondkillActivityWarehouseSku(Long id,Long seckillTimeId,Integer type){
        startPage();
//        LambdaQueryWrapper<ShopSkuStock> lqw = new LambdaQueryWrapper<>();
//        lqw.eq(ShopSkuStock::getProductId,id);
        ShopProduct shopProduct = iShopProductService.getById(id);
        if (shopProduct.getSpecType() == 1 && shopProduct.getProductType() == 0){ //多规格
            List<ShopSkuStock> list = iShopSkuStockService.getErpInventoryStuStocks(id,type);
            LambdaQueryWrapper<ShopSeckillActivityTimeProduct> seckillProductLqw = new LambdaQueryWrapper<>();
            seckillProductLqw.eq(ShopSeckillActivityTimeProduct::getProductId,id);
            seckillProductLqw.eq(ShopSeckillActivityTimeProduct::getSeckillTimeId,seckillTimeId);
            ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct = iShopSeckillActivityTimeProductService.getOne(seckillProductLqw);
            LambdaQueryWrapper<ShopSeckillActivityTimeSku> seckillSkuLqw = new LambdaQueryWrapper<>();
            if (StringUtils.isNotNull(shopSeckillActivityTimeProduct)){
                seckillSkuLqw.eq(ShopSeckillActivityTimeSku::getSeckillTimeProductId,shopSeckillActivityTimeProduct.getId());
                List<ShopSeckillActivityTimeSku> seckillSkuList = iShopSeckillActivityTimeSkuService.list(seckillSkuLqw);
                for (int i = 0; i < list.size(); i++) {
                    for (ShopSeckillActivityTimeSku shopSeckillActivityTimeSku : seckillSkuList) {
                        if (list.get(i).getId().equals(shopSeckillActivityTimeSku.getSkuStockId())) {
                            list.remove(list.get(i));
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
            LambdaQueryWrapper<ShopSeckillActivityTimeProduct> activityProductLqw = new LambdaQueryWrapper<>();
            activityProductLqw.eq(ShopSeckillActivityTimeProduct::getProductId,id);
            activityProductLqw.eq(ShopSeckillActivityTimeProduct::getSeckillTimeId,seckillTimeId);
            ShopSeckillActivityTimeProduct shopActivityProduct = iShopSeckillActivityTimeProductService.getOne(activityProductLqw);
            if (StringUtils.isNull(shopActivityProduct)) {
                List<Map<String, Object>> erpProducts = iShopSkuStockService.getErpProduct(id, type);
                Map<String,Object> erpProduct = null;
                if (erpProducts != null && erpProducts.size() > 0){
                    erpProduct = erpProducts.get(0);
                }
                if (StringUtils.isNotNull(erpProduct)) {
                    if (shopProduct.getProductType() == 0){ //单品
                        if (Objects.equals(type, WarehouseTypeEnum.BONDED.getCode())) {
                            LambdaQueryWrapper<ShopBondedWarehouse> lqw = new LambdaQueryWrapper<>();
                            lqw.eq(ShopBondedWarehouse::getProductId, id);
                            ShopBondedWarehouse shopBondedWarehouse = iShopBondedWarehouseService.getOne(lqw);
                            BigDecimal price = shopBondedWarehouse.getPrice();
                            erpProduct.put("price", price);
                        }
                        else if (Objects.equals(type, WarehouseTypeEnum.DOMESTIC.getCode())) {
                            LambdaQueryWrapper<ShopDomesticWarehouse> lqw = new LambdaQueryWrapper<>();
                            lqw.eq(ShopDomesticWarehouse::getProductId, id);
                            ShopDomesticWarehouse shopDomesticWarehouse = iShopDomesticWarehouseService.getOne(lqw);
                            BigDecimal price = shopDomesticWarehouse.getPrice();
                            erpProduct.put("price", price);
                        }
                       else if (Objects.equals(type, WarehouseTypeEnum.OVERSEAS.getCode())) {
                            LambdaQueryWrapper<ShopOverseasWarehouse> lqw = new LambdaQueryWrapper<>();
                            lqw.eq(ShopOverseasWarehouse::getProductId, id);
                            ShopOverseasWarehouse shopOverseasWarehouse = iShopOverseasWarehouseService.getOne(lqw);
                            BigDecimal price = shopOverseasWarehouse.getPrice();
                            erpProduct.put("price", price);
                        }
                    }else { //多规格
                        erpProduct.put("price", shopProduct.getPrice());
                    }
                    erpProduct.put("surplusStock", 0);
                    erpProduct.put("currentPrice", 0);
                    erpProduct.put("limitCount", 0);
                    erpProduct.put("sort", 0);
                    list.add(erpProduct);
                }
            }
            return getDataTable(list);
        }
    }
}
