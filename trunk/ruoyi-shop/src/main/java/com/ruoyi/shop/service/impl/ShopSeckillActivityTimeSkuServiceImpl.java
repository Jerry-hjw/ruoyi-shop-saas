package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.ProductPublishStatus;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.mapper.ShopSeckillActivityTimeSkuMapper;
import com.ruoyi.shop.model.ErpWarehouseStock;
import com.ruoyi.shop.model.activity.ProductDetailSkuModel;
import com.ruoyi.shop.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * 秒杀活动产品系列Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-11
 */
@Service
public class ShopSeckillActivityTimeSkuServiceImpl extends ServiceImpl<ShopSeckillActivityTimeSkuMapper, ShopSeckillActivityTimeSku> implements IShopSeckillActivityTimeSkuService {
    @Autowired
    private IShopSeckillActivityTimeProductService iShopSeckillActivityTimeProductService;
    @Autowired
    private IShopSeckillTimeSkuWarehouseService iShopSeckillTimeSkuWarehouseService;
    @Autowired
    private IShopProductService iShopProductService;
    @Autowired
    private IShopActivitySkuService iShopActivitySkuService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    @Lazy
    private AsyncHandler asyncHandler;
    @Value("${common.shopType}")
    private String shopType;
    @Autowired
    private IShopOverseasWarehouseService shopOverseasWarehouseService;
    @Autowired
    private IShopDomesticWarehouseService shopDomesticWarehouseService;
    @Autowired
    private IShopSeckillActivityTimeProductService shopSeckillActivityTimeProductService;

    @Override
    public boolean saveSecondKillSku(List<Map<String, Object>> skuForm) {
        ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct = new ShopSeckillActivityTimeProduct();
        Map<String, Object> product = skuForm.get(0);
        shopSeckillActivityTimeProduct.setCreateTime(new Date());
        shopSeckillActivityTimeProduct.setProductId(Long.valueOf(String.valueOf(product.get("productId"))));
        shopSeckillActivityTimeProduct.setSeckillTimeId(Long.valueOf(String.valueOf(product.get("seckillTimeId"))));
        ShopProduct shopProduct = iShopProductService.getById(Long.valueOf(String.valueOf(product.get("productId"))));
        Integer type = shopProduct.getSpecType();
        Long showPriceSkuId = null;
//        for (Map<String,Object> map : skuForm){
//            String showPriceSkuStatus = String.valueOf(map.get("showPriceSkuStatus"));
//            if ("1".equals(showPriceSkuStatus)){
//                showPriceSkuId = Long.valueOf(String.valueOf(map.get("id")));
//                break;
//            }
//        }
//        shopSeckillActivityTimeProduct.setShowPriceSkuId(showPriceSkuId);
        LambdaQueryWrapper<ShopSeckillActivityTimeProduct> seckillProductLqw = new LambdaQueryWrapper<>();
        seckillProductLqw.eq(ShopSeckillActivityTimeProduct::getProductId, shopSeckillActivityTimeProduct.getProductId());
        seckillProductLqw.eq(ShopSeckillActivityTimeProduct::getSeckillTimeId, shopSeckillActivityTimeProduct.getSeckillTimeId());
        ShopSeckillActivityTimeProduct existence = iShopSeckillActivityTimeProductService.getOne(seckillProductLqw);
        if (StringUtils.isNull(existence)) {
            shopSeckillActivityTimeProduct.setShelfStatus(ProductPublishStatus.ON_SALE.getCode());
            shopSeckillActivityTimeProduct.setWarehouseType(Integer.valueOf(String.valueOf(skuForm.get(0).get("wtype"))));
            iShopSeckillActivityTimeProductService.save(shopSeckillActivityTimeProduct);
        } else {
            shopSeckillActivityTimeProduct.setId(existence.getId());
        }
        List<ShopSeckillActivityTimeSku> shopSeckillActivityTimeSkuList = new ArrayList<>();
        for (Map<String, Object> map : skuForm) {
            List<ShopSeckillTimeSkuWarehouse> shopActivitySkuWarehouses = new ArrayList<>();
            ShopSeckillActivityTimeSku sku = new ShopSeckillActivityTimeSku();
            sku.setSeckillTimeProductId(shopSeckillActivityTimeProduct.getId());
            if (type == 1) {
                sku.setSkuStockId(Long.valueOf(String.valueOf(map.get("id"))));
            }
            sku.setCount((Integer) map.get("count"));
            sku.setSurplusStock((Integer) map.get("surplusStock"));
            sku.setLimitCount((Integer) map.get("limitCount"));
            sku.setSort((Integer) map.get("sort"));
            sku.setCreateTime(new Date());
            sku.setPrice(new BigDecimal(String.valueOf(map.get("currentPrice"))));
            List<Map<String, Object>> warehouseData = (ArrayList<Map<String, Object>>) map.get("warehouseData");
            if (StringUtils.isNull(warehouseData) || warehouseData.size() == 0) {
                List<Map<String, Object>> warehouses = new ArrayList<>();
                List<ErpWarehouseStock> es = iShopActivitySkuService.getWarehouseData(Long.valueOf(String.valueOf(map.get("id"))), Integer.valueOf(String.valueOf(skuForm.get(0).get("wtype"))), shopSeckillActivityTimeProduct.getProductId());
                for (ErpWarehouseStock e : es) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", e.getId());
                    m.put("name", e.getName());
                    m.put("stockQuantity", e.getStockQuantity());
                    m.put("count", 0);
                    m.put("skuStockId", e.getSkuStockId());
                    m.put("productId", e.getProductId());
                    warehouses.add(m);
                }
                warehouseData = warehouses;
            }
            if (StringUtils.isNotNull(warehouseData) && warehouseData.size() > 0) {
                this.save(sku);
                shopSeckillActivityTimeSkuList.add(sku);
                for (int i = 0; i < warehouseData.size(); i++) {
                    ShopSeckillTimeSkuWarehouse shopActivitySkuWarehouse = new ShopSeckillTimeSkuWarehouse();
                    Map<String, Object> w = warehouseData.get(i);
                    shopActivitySkuWarehouse.setSeckillTimeSkuId(sku.getId());
                    shopActivitySkuWarehouse.setCount(Integer.valueOf(String.valueOf(w.get("count"))));
                    shopActivitySkuWarehouse.setCreateTime(new Date());
                    shopActivitySkuWarehouse.setWarehouseId(Long.valueOf(String.valueOf(w.get("id"))));
                    shopActivitySkuWarehouses.add(shopActivitySkuWarehouse);
                }
                iShopSeckillTimeSkuWarehouseService.saveBatch(shopActivitySkuWarehouses);
            } else {
                this.save(sku);
            }
//            shopSeckillActivityTimeSkuList.add(sku);
        }
        for (Map<String, Object> map : skuForm) {
            String showPriceSkuStatus = String.valueOf(map.get("showPriceSkuStatus"));
            if ("1".equals(showPriceSkuStatus)) {
                for (ShopSeckillActivityTimeSku sku : shopSeckillActivityTimeSkuList) {
                    Long id = sku.getId();
                    Long skuId = sku.getSkuStockId();
                    if (skuId == null) {
                        Long activityProduct = sku.getSeckillTimeProductId();
                        ShopSeckillActivityTimeProduct p = iShopSeckillActivityTimeProductService.getById(activityProduct);
                        skuId = p.getProductId();
                    }
                    String skuIdMap = String.valueOf(map.get("id"));
                    if (String.valueOf(skuId).equals(skuIdMap)) {
                        showPriceSkuId = id;
                        break;
                    }
                }
            }
        }
        shopSeckillActivityTimeProduct.setShowPriceSkuId(showPriceSkuId);
        iShopSeckillActivityTimeProductService.updateById(shopSeckillActivityTimeProduct);
//        this.saveBatch(shopSeckillActivityTimeSkuList);
        return true;
    }

    @Override
    public boolean editSecondKillSku(List<Map<String, Object>> skuForm) {
        List<ShopSeckillActivityTimeSku> shopSeckillActivityTimeSkuList = new ArrayList<>();
        List<ShopSeckillActivityTimeSku> skus = new ArrayList<>();
        Long showPriceSkuId;
        List<ShopSeckillTimeSkuWarehouse> shopSeckillTimeSkuWarehouses = new ArrayList<>();
        for (Map<String, Object> map : skuForm) {
            ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = this.getById(Long.valueOf(String.valueOf(map.get("id"))));
            ShopSeckillActivityTimeProduct seckillActivityTimeProduct = shopSeckillActivityTimeProductService.getById(shopSeckillActivityTimeSku.getSeckillTimeProductId());
            if(shopType.equals(Constants.SHOP_TYPE_DOMESTIC)) {
                ShopDomesticWarehouse warehouse = shopDomesticWarehouseService.getOneByProductId(seckillActivityTimeProduct.getProductId());
                if(ProductPublishStatus.OFF_SALE.getCode().equals(warehouse.getStatus())){
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"商品已下架");
                }
            }else {
                ShopOverseasWarehouse warehouse = shopOverseasWarehouseService.getOneByProductId(seckillActivityTimeProduct.getProductId());
                if(ProductPublishStatus.OFF_SALE.getCode().equals(warehouse.getStatus())){
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"商品已下架");
                }
            }
            shopSeckillActivityTimeSku.setPriceOld(shopSeckillActivityTimeSku.getPrice());

            shopSeckillActivityTimeSku.setId(Long.valueOf(String.valueOf(map.get("id"))));
            shopSeckillActivityTimeSku.setCount(Integer.valueOf(String.valueOf(map.get("surplusStock"))));
            shopSeckillActivityTimeSku.setLimitCount(Integer.valueOf(String.valueOf(map.get("limitCount"))));
            shopSeckillActivityTimeSku.setSort(Integer.valueOf(String.valueOf(map.get("sort"))));
            shopSeckillActivityTimeSku.setSurplusStock(Integer.valueOf(String.valueOf(map.get("surplusStock"))));
            shopSeckillActivityTimeSku.setPrice(new BigDecimal(String.valueOf(map.get("currentPrice"))));
            shopSeckillActivityTimeSkuList.add(shopSeckillActivityTimeSku);
            if ("1".equals(String.valueOf(map.get("showPriceSkuStatus")))) {
                showPriceSkuId = shopSeckillActivityTimeSku.getId();
                ShopSeckillActivityTimeProduct shopSeckillActivityTimeProduct = new ShopSeckillActivityTimeProduct();
                shopSeckillActivityTimeProduct.setId(Long.valueOf(String.valueOf(map.get("productId"))));
                shopSeckillActivityTimeProduct.setShowPriceSkuId(showPriceSkuId);
                iShopSeckillActivityTimeProductService.updateById(shopSeckillActivityTimeProduct);
            }
            List<Map<String, Object>> warehouseData = (ArrayList<Map<String, Object>>) map.get("warehouseData");
            if (StringUtils.isNotNull(warehouseData) && warehouseData.size() > 0) {
                skus.add(shopSeckillActivityTimeSku);
                for (int i = 0; i < warehouseData.size(); i++) {
                    ShopSeckillTimeSkuWarehouse shopActivitySkuWarehouse = new ShopSeckillTimeSkuWarehouse();
                    Map<String, Object> w = warehouseData.get(i);
                    shopActivitySkuWarehouse.setSeckillTimeSkuId(Long.valueOf(String.valueOf(map.get("id"))));
                    shopActivitySkuWarehouse.setCount(Integer.valueOf(String.valueOf(w.get("count"))));
                    shopActivitySkuWarehouse.setCreateTime(new Date());
                    shopActivitySkuWarehouse.setWarehouseId(Long.valueOf(String.valueOf(w.get("id"))));
                    shopSeckillTimeSkuWarehouses.add(shopActivitySkuWarehouse);
                }
            }
        }
        if (skus.size() > 0) {
            baseMapper.deleteSkuWarehouse(skus);
        }
        iShopSeckillTimeSkuWarehouseService.saveBatch(shopSeckillTimeSkuWarehouses);
        this.updateBatchById(shopSeckillActivityTimeSkuList);
        //同步修改购物车的价格
        asyncHandler.updateCartItemPriceBySeckill(shopSeckillActivityTimeSkuList, tokenService.getLoginUser(ServletUtils.getRequest()));
        return true;
    }

    @Override
    public boolean searchIfHaveSecondkillProduct(Long productId, Long seckillTimeId) {
        boolean b = false;
        LambdaQueryWrapper<ShopSeckillActivityTimeProduct> seckillProductLqw = new LambdaQueryWrapper<>();
        seckillProductLqw.eq(ShopSeckillActivityTimeProduct::getProductId, productId);
        seckillProductLqw.eq(ShopSeckillActivityTimeProduct::getSeckillTimeId, seckillTimeId);
        ShopSeckillActivityTimeProduct existence = iShopSeckillActivityTimeProductService.getOne(seckillProductLqw);
        if (StringUtils.isNotNull(existence)) {
            b = true;
        }
        return b;
    }

    @Override
    public List<ProductDetailSkuModel> getProductDetailSkuModel(Long activityProductId) {
        return baseMapper.getProductDetailSkuModel(activityProductId);
    }

    @Override
    public ShopSeckillActivityTimeSku getByAcProductId(Long activityProductId, Long id, Long skuId) {
        LambdaQueryWrapper<ShopSeckillActivityTimeSku> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopSeckillActivityTimeSku::getSeckillTimeProductId, activityProductId);
        if (id != null) {
            queryWrapper.eq(ShopSeckillActivityTimeSku::getId, id);
        }
        if (skuId != null) {
            queryWrapper.eq(ShopSeckillActivityTimeSku::getSkuStockId, skuId);
        }
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ProductRfidModel> getRfidList(ErpRfidForm rfidForm) {
        return baseMapper.getRfidList(rfidForm);
    }
}
