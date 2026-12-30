package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * 人气推荐商品Controller
 *
 * @author ruoyi
 * @date 2021-03-03
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/recommend/product" )
public class ShopHomeRecommendProductController extends BaseController {

    private final IShopHomeRecommendProductService iShopHomeRecommendProductService;
    @Autowired
    private IShopProductService iShopProductService;

    private final IShopBondedWarehouseService iShopBondedWarehouseService;

    private final IShopDomesticWarehouseService iShopDomesticWarehouseService;

    private final IShopOverseasWarehouseService iShopOverseasWarehouseService;

    /**
     * 查询人气推荐商品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:recommend:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopHomeRecommendProduct shopHomeRecommendProduct)
    {
        startPage();
        LambdaQueryWrapper<ShopHomeRecommendProduct> lqw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(shopHomeRecommendProduct.getProductName())){
            lqw.like(ShopHomeRecommendProduct::getProductName ,shopHomeRecommendProduct.getProductName());
        }
        if (shopHomeRecommendProduct.getRecommendStatus() != null){
            lqw.like(ShopHomeRecommendProduct::getRecommendStatus ,shopHomeRecommendProduct.getRecommendStatus());
        }
        if (shopHomeRecommendProduct.getSort() != null){
            lqw.like(ShopHomeRecommendProduct::getSort ,shopHomeRecommendProduct.getSort());
        }
        if (shopHomeRecommendProduct.getWarehouseType() != null){
            lqw.eq(ShopHomeRecommendProduct::getWarehouseType,shopHomeRecommendProduct.getWarehouseType());
        }
        lqw.orderByAsc(true,ShopHomeRecommendProduct::getSort);
        List<ShopHomeRecommendProduct> list = iShopHomeRecommendProductService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 查询人气推荐商品列表
     */
    @PreAuthorize("@ss.hasPermi('shop:recommend:list')")
    @GetMapping("/selseList")
    public TableDataInfo selseList(ShopProduct shopProduct)
    {
//        List<Long> listId=iShopHomeRecommendProductService.getRecommendProduct();
//        List<ShopProduct> data = new ArrayList<>();
//        PageDomain pageDomain = TableSupport.buildPageRequest();
//        Integer pageNum = pageDomain.getPageNum();
//        Integer pageSize = pageDomain.getPageSize();
        startPage();
//        LambdaQueryWrapper<ShopProduct> lqw = new LambdaQueryWrapper<ShopProduct>();
//        if (StringUtils.isNotBlank(shopProduct.getName())){
//            lqw.like(ShopProduct::getName ,shopProduct.getName());
//        }
//        lqw.eq(ShopProduct::getDeleteStatus,0);
//        if (!listId.isEmpty()){
//            lqw.notIn(ShopProduct::getId,listId);
//        }
        List<ShopProduct> list = iShopProductService.getShopProductDetail(shopProduct.getName());
//        for (ShopProduct p : list){
//            String belongWarehouse = p.getBelongWarehouse();
//            if (StringUtils.isNotNull(belongWarehouse)){
//                String[] warehouse = belongWarehouse.split(",");
//                LambdaQueryWrapper<ShopHomeRecommendProduct> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//                lambdaQueryWrapper.eq(ShopHomeRecommendProduct::getProductId,p.getId());
//                List<ShopHomeRecommendProduct> shopHomeRecommendProductList = iShopHomeRecommendProductService.list(lambdaQueryWrapper);
//                if (StringUtils.isNull(shopHomeRecommendProductList) || shopHomeRecommendProductList.size() == 0 || shopHomeRecommendProductList.size() < warehouse.length){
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
//        return tableDataInfo;
//        List<ShopProduct> list = iShopProductService.list(lqw);
        return getDataTable(list);
    }

    /**
     * 导出人气推荐商品列表
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:export')" )
    @Log(title = "人气推荐商品" , businessType = BusinessType.EXPORT)
    @GetMapping("/export" )
    public AjaxResult export(ShopHomeRecommendProduct shopHomeRecommendProduct) {
        LambdaQueryWrapper<ShopHomeRecommendProduct> lqw = new LambdaQueryWrapper<>(shopHomeRecommendProduct);
        List<ShopHomeRecommendProduct> list = iShopHomeRecommendProductService.list(lqw);
        ExcelUtil<ShopHomeRecommendProduct> util = new ExcelUtil<>(ShopHomeRecommendProduct.class);
        return util.exportExcel(list, "product" );
    }

    /**
     * 批量导入商品列表
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:export')" )
    @Log(title = "人气推荐商品" , businessType = BusinessType.EXPORT)
    @PostMapping("/createProduct")
    public AjaxResult createProduct(@RequestBody List<ShopHomeRecommendProduct> shopHomeRecommendProductList) {
        for (ShopHomeRecommendProduct shopHomeRecommendProduct:shopHomeRecommendProductList) {
            shopHomeRecommendProduct.setSort(0);
            shopHomeRecommendProduct.setRecommendStatus(1);
            Integer warehouseType = shopHomeRecommendProduct.getWarehouseType();
            ShopProduct shopProduct = iShopProductService.getById(shopHomeRecommendProduct.getProductId());
            if (shopProduct.getProductType() == 0){

                if (warehouseType.equals(WarehouseTypeEnum.BONDED.getCode())){
                    LambdaQueryWrapper<ShopBondedWarehouse> lqw = new LambdaQueryWrapper<>();
                    lqw.eq(ShopBondedWarehouse::getProductId,shopHomeRecommendProduct.getProductId());
                    ShopBondedWarehouse shopBondedWarehouse = iShopBondedWarehouseService.getOne(lqw);
                    BigDecimal price = shopBondedWarehouse.getPrice();
                    BigDecimal originalPrice = shopBondedWarehouse.getOriginalPrice();
                    shopHomeRecommendProduct.setPrice(price);
                    shopHomeRecommendProduct.setOriginalPrice(originalPrice);
                }
                if (warehouseType.equals(WarehouseTypeEnum.DOMESTIC.getCode())){
                    LambdaQueryWrapper<ShopDomesticWarehouse> lqw = new LambdaQueryWrapper<>();
                    lqw.eq(ShopDomesticWarehouse::getProductId,shopHomeRecommendProduct.getProductId());
                    ShopDomesticWarehouse shopDomesticWarehouse = iShopDomesticWarehouseService.getOne(lqw);
                    BigDecimal price = shopDomesticWarehouse.getPrice();
                    BigDecimal originalPrice = shopDomesticWarehouse.getOriginalPrice();
                    shopHomeRecommendProduct.setPrice(price);
                    shopHomeRecommendProduct.setOriginalPrice(originalPrice);
                }
                if (warehouseType.equals(WarehouseTypeEnum.OVERSEAS.getCode())){
                    LambdaQueryWrapper<ShopOverseasWarehouse> lqw = new LambdaQueryWrapper<>();
                    lqw.eq(ShopOverseasWarehouse::getProductId,shopHomeRecommendProduct.getProductId());
                    ShopOverseasWarehouse shopOverseasWarehouse = iShopOverseasWarehouseService.getOne(lqw);
                    BigDecimal price = shopOverseasWarehouse.getPrice();
                    BigDecimal originalPrice = shopOverseasWarehouse.getOriginalPrice();
                    shopHomeRecommendProduct.setPrice(price);
                    shopHomeRecommendProduct.setOriginalPrice(originalPrice);
                }
            }else {
                shopHomeRecommendProduct.setPrice(shopProduct.getPrice());
                shopHomeRecommendProduct.setOriginalPrice(shopProduct.getOriginalPrice());
            }

        }
        return toAjax(iShopHomeRecommendProductService.saveOrUpdateBatch(shopHomeRecommendProductList) ? 1 : 0);
    }

    /**
     * 获取人气推荐商品详细信息
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:query')" )
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopHomeRecommendProductService.getById(id));
    }

    /**
     * 新增人气推荐商品
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:add')" )
    @Log(title = "人气推荐商品" , businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopHomeRecommendProduct shopHomeRecommendProduct) {
        return toAjax(iShopHomeRecommendProductService.save(shopHomeRecommendProduct) ? 1 : 0);
    }

    /**
     * 修改人气推荐商品
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:edit')" )
    @Log(title = "人气推荐商品" , businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopHomeRecommendProduct shopHomeRecommendProduct) {
        return toAjax(iShopHomeRecommendProductService.updateById(shopHomeRecommendProduct) ? 1 : 0);
    }

    /**
     * 批量修改修改人气推荐商品
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:edit')" )
    @Log(title = "人气推荐商品" , businessType = BusinessType.UPDATE)
    @GetMapping("/{state}/{ids}")
    public AjaxResult edits(@PathVariable("state" ) String state,@PathVariable Long[] ids) {
        List<ShopHomeRecommendProduct> shopHomeRecommendProductList=new ArrayList<>();
        for (Long id : ids) {
            ShopHomeRecommendProduct shopHomeRecommendProduct = new ShopHomeRecommendProduct();
            shopHomeRecommendProduct.setId(id);
            shopHomeRecommendProduct.setRecommendStatus(Integer.valueOf(state));
            shopHomeRecommendProductList.add(shopHomeRecommendProduct);
        }
        logger.info("----------------------shopHomeRecommendProduct----------"+ shopHomeRecommendProductList);
        return toAjax(iShopHomeRecommendProductService.updateBatchById(shopHomeRecommendProductList) ? 1 : 0);
    }


    /**
     * 删除人气推荐商品
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:remove')" )
    @Log(title = "人气推荐商品" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}" )
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(iShopHomeRecommendProductService.removeByIds(Arrays.asList(ids)) ? 1 : 0);
    }

    /**
     * 人气推荐商品详细
     */
    @PreAuthorize("@ss.hasPermi('recommend:product:list')" )
    @GetMapping(value = "/details/{id}" )
    public AjaxResult details(@PathVariable("id" ) Long id) {
        return AjaxResult.success(iShopHomeRecommendProductService.getById(id));
    }

    @RequestMapping(value = "/get/warehouseType",method = RequestMethod.GET)
    @ResponseBody
    public AjaxResult getWarehouseType(Long productId){
        ShopProduct shopProduct = iShopProductService.getById(productId);
        String warehouseType = shopProduct.getBelongWarehouse();
        List<Map<String,Object>> type = new ArrayList<>();
        if (StringUtils.isNotNull(warehouseType)){
            String[] stringList = warehouseType.split(",");
            List<Integer> integerList = new ArrayList<>();
            for (String s : stringList){
                integerList.add(Integer.valueOf(s));
            }
            LambdaQueryWrapper<ShopHomeRecommendProduct> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(ShopHomeRecommendProduct::getProductId,productId);
            List<ShopHomeRecommendProduct> shopHomeRecommendProductList = iShopHomeRecommendProductService.list(lambdaQueryWrapper);
            for (ShopHomeRecommendProduct shopHomeRecommendProduct : shopHomeRecommendProductList){
                for (int i = 0; i < integerList.size(); i++) {
                    if (shopHomeRecommendProduct.getWarehouseType().equals(integerList.get(i))){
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
