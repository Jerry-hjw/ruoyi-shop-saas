package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.form.ErpRfidForm;
import com.ruoyi.model.ProductRfidModel;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.ProductPublishStatus;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.mapper.ShopActivitySkuMapper;
import com.ruoyi.shop.model.ErpWarehouseStock;
import com.ruoyi.shop.model.activity.ProductDetailSkuModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.system.service.ISysConfigService;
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
public class ShopActivitySkuServiceImpl extends ServiceImpl<ShopActivitySkuMapper, ShopActivitySku> implements IShopActivitySkuService {

    @Autowired
    private IShopActivityProductService iShopActivityProductService;
    @Autowired
    private IShopActivitySkuWarehouseService iShopActivitySkuWarehouseService;
    @Autowired
    private IShopProductService iShopProductService;
    @Autowired
    @Lazy
    private AsyncHandler asyncHandler;
    @Autowired
    private IShopBondedWarehouseService iShopBondedWarehouseService;
    @Autowired
    private IShopOverseasWarehouseService iShopOverseasWarehouseService;
    @Autowired
    private IShopDomesticWarehouseService iShopDomesticWarehouseService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Value("${common.shopType}")
    private String shopType;
    @Autowired
    private IShopOverseasWarehouseService shopOverseasWarehouseService;
    @Autowired
    private IShopDomesticWarehouseService shopDomesticWarehouseService;
    @Autowired
    private IShopActivityProductService shopActivityProductService;


    @Override
    public boolean saveSecondKillSku(List<Map<String, Object>> skuForm) {
        ShopActivityProduct shopActivityProduct = new ShopActivityProduct();
        Map<String, Object> product = skuForm.get(0);
        shopActivityProduct.setCreateTime(new Date());
        shopActivityProduct.setProductId(Long.valueOf(String.valueOf(product.get("productId"))));
        ShopProduct shopProduct = iShopProductService.getById(Long.valueOf(String.valueOf(product.get("productId"))));
        Integer type = shopProduct.getSpecType();
        shopActivityProduct.setActivityId(Long.valueOf(String.valueOf(product.get("activityId"))));
        Long showPriceSkuId = null;
//        for (Map<String,Object> map : skuForm){
//            String showPriceSkuStatus = String.valueOf(map.get("showPriceSkuStatus"));
//            if ("1".equals(showPriceSkuStatus)){
//                showPriceSkuId = Long.valueOf(String.valueOf(map.get("id")));
//                break;
//            }
//        }
//        shopActivityProduct.setShowPriceSkuId(showPriceSkuId);
        LambdaQueryWrapper<ShopActivityProduct> activityProductLqw = new LambdaQueryWrapper<>();
        activityProductLqw.eq(ShopActivityProduct::getProductId, shopActivityProduct.getProductId());
        activityProductLqw.eq(ShopActivityProduct::getActivityId, shopActivityProduct.getActivityId());
        ShopActivityProduct existence = iShopActivityProductService.getOne(activityProductLqw);
        if (StringUtils.isNull(existence)) {
            shopActivityProduct.setShelfStatus(ProductPublishStatus.ON_SALE.getCode());
            shopActivityProduct.setWarehouseType(Integer.valueOf(String.valueOf(skuForm.get(0).get("wtype"))));
            iShopActivityProductService.save(shopActivityProduct);
        } else {
            shopActivityProduct.setId(existence.getId());
//            if (StringUtils.isNotNull(showPriceSkuId)){
////                existence.setShowPriceSkuId(showPriceSkuId);
//                iShopActivityProductService.updateById(existence);
//            }
        }
        List<ShopActivitySku> shopActivitySkuList = new ArrayList<>();
        for (Map<String, Object> map : skuForm) {
            List<ShopActivitySkuWarehouse> shopActivitySkuWarehouses = new ArrayList<>();
            ShopActivitySku sku = new ShopActivitySku();
            sku.setActivityProductId(shopActivityProduct.getId());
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
                List<ErpWarehouseStock> es = this.getWarehouseData(Long.valueOf(String.valueOf(map.get("id"))), Integer.valueOf(String.valueOf(skuForm.get(0).get("wtype"))), shopActivityProduct.getProductId());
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
            if (warehouseData.size() > 0) {
                this.save(sku);
                shopActivitySkuList.add(sku);
                for (Map<String, Object> warehouseDatum : warehouseData) {
                    ShopActivitySkuWarehouse shopActivitySkuWarehouse = new ShopActivitySkuWarehouse();
                    shopActivitySkuWarehouse.setActivitySkuId(sku.getId());
                    shopActivitySkuWarehouse.setCount(Integer.valueOf(String.valueOf(warehouseDatum.get("count"))));
                    shopActivitySkuWarehouse.setCreateTime(new Date());
                    shopActivitySkuWarehouse.setWarehouseId(Long.valueOf(String.valueOf(warehouseDatum.get("id"))));
                    shopActivitySkuWarehouses.add(shopActivitySkuWarehouse);
                }
                iShopActivitySkuWarehouseService.saveBatch(shopActivitySkuWarehouses);
            } else {
                this.save(sku);
            }
//            shopActivitySkuList.add(sku);
        }
        for (Map<String, Object> map : skuForm) {
            String showPriceSkuStatus = String.valueOf(map.get("showPriceSkuStatus"));
            if ("1".equals(showPriceSkuStatus)) {
                for (ShopActivitySku sku : shopActivitySkuList) {
                    Long id = sku.getId();
                    Long skuId = sku.getSkuStockId();
                    if (skuId == null) {
                        Long activityProduct = sku.getActivityProductId();
                        ShopActivityProduct p = iShopActivityProductService.getById(activityProduct);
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
        shopActivityProduct.setShowPriceSkuId(showPriceSkuId);
        iShopActivityProductService.updateById(shopActivityProduct);
//        this.saveBatch(shopActivitySkuList);
        return true;
    }

    @Override
    public boolean editSecondKillSku(List<Map<String, Object>> skuForm) {
        List<ShopActivitySku> shopActivitySkuList = new ArrayList<>();
        List<ShopActivitySku> skus = new ArrayList<>();
        Long showPriceSkuId;
        List<ShopActivitySkuWarehouse> shopActivitySkuWarehouses = new ArrayList<>();
        boolean b = true;
        for (Map<String, Object> map : skuForm) {
            ShopActivitySku shopActivitySku = this.getById(Long.valueOf(String.valueOf(map.get("id"))));
            ShopActivityProduct activityProduct = shopActivityProductService.getById(shopActivitySku.getActivityProductId());
            if(shopType.equals(Constants.SHOP_TYPE_DOMESTIC)) {
                ShopDomesticWarehouse warehouse = shopDomesticWarehouseService.getOneByProductId(activityProduct.getProductId());
                if(ProductPublishStatus.OFF_SALE.getCode().equals(warehouse.getStatus())){
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"商品已下架");
                }
            }else {
                ShopOverseasWarehouse warehouse = shopOverseasWarehouseService.getOneByProductId(activityProduct.getProductId());
                if(ProductPublishStatus.OFF_SALE.getCode().equals(warehouse.getStatus())){
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"商品已下架");
                }
            }
            shopActivitySku.setPriceOld(shopActivitySku.getPrice());

            shopActivitySku.setId(Long.valueOf(String.valueOf(map.get("id"))));
            shopActivitySku.setCount(Integer.valueOf(String.valueOf(map.get("surplusStock"))));
            shopActivitySku.setLimitCount(Integer.valueOf(String.valueOf(map.get("limitCount"))));
            shopActivitySku.setSort(Integer.valueOf(String.valueOf(map.get("sort"))));
            shopActivitySku.setSurplusStock(Integer.valueOf(String.valueOf(map.get("surplusStock"))));
            shopActivitySku.setPrice(new BigDecimal(String.valueOf(map.get("currentPrice"))));
            shopActivitySkuList.add(shopActivitySku);
            if ("1".equals(String.valueOf(map.get("showPriceSkuStatus")))) {
                showPriceSkuId = shopActivitySku.getId();
                ShopActivityProduct shopActivityProduct = new ShopActivityProduct();
                shopActivityProduct.setId(Long.valueOf(String.valueOf(map.get("productId"))));
                shopActivityProduct.setShowPriceSkuId(showPriceSkuId);
                iShopActivityProductService.updateById(shopActivityProduct);
                b = false;
            }
            List<Map<String, Object>> warehouseData = (ArrayList<Map<String, Object>>) map.get("warehouseData");
            if (StringUtils.isNotNull(warehouseData) && warehouseData.size() > 0) {
                skus.add(shopActivitySku);
                for (Map<String, Object> warehouseDatum : warehouseData) {
                    ShopActivitySkuWarehouse shopActivitySkuWarehouse = new ShopActivitySkuWarehouse();
                    shopActivitySkuWarehouse.setActivitySkuId(Long.valueOf(String.valueOf(map.get("id"))));
                    shopActivitySkuWarehouse.setCount(Integer.valueOf(String.valueOf(warehouseDatum.get("count"))));
                    shopActivitySkuWarehouse.setCreateTime(new Date());
                    shopActivitySkuWarehouse.setWarehouseId(Long.valueOf(String.valueOf(warehouseDatum.get("id"))));
                    shopActivitySkuWarehouses.add(shopActivitySkuWarehouse);
                }
            }
        }
        if (skuForm.size() > 0 && b) {
            ShopActivityProduct shopActivityProduct = new ShopActivityProduct();
            shopActivityProduct.setId(Long.valueOf(String.valueOf(skuForm.get(0).get("productId"))));
            shopActivityProduct.setShowPriceSkuId(0L);
            iShopActivityProductService.updateById(shopActivityProduct);
        }
        this.updateBatchById(shopActivitySkuList);
        if (skus.size() > 0) {
            baseMapper.deleteSkuWarehouse(skus);
        }
        iShopActivitySkuWarehouseService.saveBatch(shopActivitySkuWarehouses);
        //同步修改购物车的价格
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        asyncHandler.updateCartItemPriceByActivity(shopActivitySkuList, loginUser);
        return true;
    }

    @Override
    public boolean searchIfHaveActivityProduct(Long productId, Long activityId) {
        boolean b = false;
        LambdaQueryWrapper<ShopActivityProduct> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopActivityProduct::getProductId, productId);
        lqw.eq(ShopActivityProduct::getActivityId, activityId);
        ShopActivityProduct existence = iShopActivityProductService.getOne(lqw);
        if (StringUtils.isNotNull(existence)) {
            b = true;
        }
        return b;
    }

    @Override
    public List<ErpWarehouseStock> getWarehouseData(Long skuId, Integer warehouseType, Long productId) {
        ShopProduct shopProduct = iShopProductService.getById(productId);
        Integer type = shopProduct.getSpecType();
        List<ErpWarehouseStock> erpWarehouseStocks;
        if (type == 1) {
            erpWarehouseStocks = baseMapper.selectWarehouseData(skuId, warehouseType);
        } else {
            erpWarehouseStocks = baseMapper.selectWarehouseDataByProductId(productId, warehouseType);

        }
        return erpWarehouseStocks;
    }

    @Override
    public List<Map<String, Object>> getWarehouseType(Long productId) {
        List<Map<String, Object>> data = new ArrayList<>();
        List<Map<String, Object>> list = baseMapper.selectWarehouseType(productId);
        for (Map<String, Object> map : list) {
            Integer type = (Integer) map.get("type");
            if (type == 0) {
                LambdaQueryWrapper<ShopBondedWarehouse> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(ShopBondedWarehouse::getProductId, productId);
                ShopBondedWarehouse shopBondedWarehouse = iShopBondedWarehouseService.getOne(lambdaQueryWrapper);
                if (StringUtils.isNotNull(shopBondedWarehouse)) {
                    if (shopBondedWarehouse.getDeleteStatus() == 0 && shopBondedWarehouse.getStatus() == 1) {
                        data.add(map);
                    }
                } else {
                    data.add(map);
                }
            } else if (type == 1) {
                LambdaQueryWrapper<ShopDomesticWarehouse> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(ShopDomesticWarehouse::getProductId, productId);
                ShopDomesticWarehouse shopDomesticWarehouse = iShopDomesticWarehouseService.getOne(lambdaQueryWrapper);
                if (StringUtils.isNotNull(shopDomesticWarehouse)) {
                    if (shopDomesticWarehouse.getDeleteStatus() == 0 && shopDomesticWarehouse.getStatus() == 1) {
                        data.add(map);
                    }
                } else {
                    data.add(map);
                }
            } else {
                LambdaQueryWrapper<ShopOverseasWarehouse> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(ShopOverseasWarehouse::getProductId, productId);
                ShopOverseasWarehouse shopOverseasWarehouse = iShopOverseasWarehouseService.getOne(lambdaQueryWrapper);
                if (StringUtils.isNotNull(shopOverseasWarehouse)) {
                    if (shopOverseasWarehouse.getDeleteStatus() == 0 && shopOverseasWarehouse.getStatus() == 1) {
                        data.add(map);
                    }
                } else {
                    data.add(map);
                }
            }
        }
        return data;
    }

    @Override
    public List<ProductDetailSkuModel> getProductDetailSkuModel(Long activityProductId) {
        return baseMapper.getProductDetailSkuModel(activityProductId);
    }

    @Override
    public ShopActivitySku getByAcProductId(Long activityProductId, Long id, Long skuId) {
        LambdaQueryWrapper<ShopActivitySku> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopActivitySku::getActivityProductId, activityProductId);
        if (id != null) {
            queryWrapper.eq(ShopActivitySku::getId, id);
        }
        if (skuId != null) {
            queryWrapper.eq(ShopActivitySku::getSkuStockId, skuId);
        }
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ProductRfidModel> getRfidList(ErpRfidForm rfidForm) {
        return baseMapper.getRfidList(rfidForm);
    }

    @Override
    public List<ErpWarehouseStock> getWarehouseDataNew(Long skuId, Integer warehouseType, Long productId) {
        ShopProduct shopProduct = iShopProductService.getById(productId);
        Integer type = shopProduct.getSpecType();
        //剔除加盟商仓库的数据
        Integer id = Integer.valueOf(sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.ERP_CONFIG, SystemConfigConstant.FRANCHISEE_WAREHOUSE_ID));
        List<ErpWarehouseStock> erpWarehouseStocks;
        if (type == 1) {
            erpWarehouseStocks = baseMapper.selectWarehouseData(skuId, warehouseType);
        } else {
            erpWarehouseStocks = baseMapper.selectWarehouseDataByProductIdNew(productId, warehouseType, id);
            //List<ErpWarehouseStock> erpWarehouseStocks = shopActivitySkuMapper.selectWarehouseDataByProductIdNew(productId, warehouseType);
        }
        return erpWarehouseStocks;

    }

    @Override
    public List<ErpWarehouseStock> selectExistenceWarehouseData(Long id) {
        return baseMapper.selectExistenceWarehouseData(id);
    }
}
