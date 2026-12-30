package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.ShopActivityStatusEnums;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.erp.common.enums.RfidStatusLogOperateTypeEnum;
import com.ruoyi.erp.common.enums.SourceTypeEnums;
import com.ruoyi.erp.common.enums.WarehouseProductTypeEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.handler.InventoryHandler;
import com.ruoyi.erp.handler.SubInventoryHandler;
import com.ruoyi.model.SubInventorModel;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.erp.tools.RfidStatusLogTools;
import com.ruoyi.shop.common.enums.ActivityStatusEnum;
import com.ruoyi.shop.common.enums.ProductPublishStatus;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.mapper.ShopActivityMapper;
import com.ruoyi.shop.mapper.ShopProductDetailMapper;
import com.ruoyi.shop.model.ShopActivityHistoryModel;
import com.ruoyi.shop.service.*;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * seckillActivityService业务层处理
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@Service
public class ShopActivityServiceImpl extends ServiceImpl<ShopActivityMapper, ShopActivity> implements IShopActivityService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopActivitySkuService shopActivitySkuService;

    @Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;

    @Autowired
    private IShopActivitySkuWarehouseProductsService shopActivitySkuWarehouseProductsService;

    @Autowired
    private RfidStatusLogTools rfidStatusLogTools;

    @Autowired
    private IShopActivityProductService shopActivityProductService;

    @Autowired
    private IShopActivitySkuWarehouseService shopActivitySkuWarehouseService;

    @Autowired
    private SubInventoryHandler subInventoryHandler;

    @Autowired
    private InventoryHandler inventoryHandler;

    @Autowired
    private ShopProductDetailMapper shopProductDetailMapper;


    @Override
    public List<ShopActivity> getActivityList(Integer currentPage, Integer pageSize) {
        if (StringUtils.isNotNull(currentPage) && StringUtils.isNotNull(pageSize)) {
            PageHelper.startPage(currentPage, pageSize);
        }
        LambdaQueryWrapper<ShopActivity> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopActivity::getAuditStatus, ActivityAuditStatusEnums.approved.getCode());
        lqw.eq(ShopActivity::getStatus, ShopActivityStatusEnums.IN_PROGRESS.getCode());
        lqw.orderByAsc(ShopActivity::getSort);
        return this.list(lqw);
    }

    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
//    public boolean activityAudit(ShopActivity shopActivity) {
//        boolean b;
//        try{
//            Map<String, SubInventorModel> oSubWarehouses = null;
//            this.updateById(shopActivity);
//            if (ActivityAuditStatusEnums.approved.getCode().equals(shopActivity.getAuditStatus())){
//                List<ErpInventoryHistory> updateInventoryHistoryList = new ArrayList<>();
//                List<ErpInventory> updateInventoryList = new ArrayList<>();
//                List<ShopActivityHistoryModel> shopActivityHistoryModels = shopActivityMapper.getShopActivityHistoryModel(shopActivity.getId());
//                shopActivityHistoryModels.removeAll(Collections.singleton(null));
//                for (ShopActivityHistoryModel history : shopActivityHistoryModels){
//                    LambdaQueryWrapper<ErpInventory> lqw = new LambdaQueryWrapper<>();
//                    lqw.eq(ErpInventory::getProductId,history.getProductId());
//                    if (history.getSkuStockId() != null){
//                        lqw.eq(ErpInventory::getSkuStockId,history.getSkuStockId());
//                    }
//                    lqw.eq(ErpInventory::getWarehouseId,history.getWarehouseId());
//                    ErpInventory erpInventory = iErpInventoryService.getOne(lqw);
//                    if (erpInventory != null){
//                        Integer count = history.getCount();
//                        Long unit = erpInventory.getUnitId();
//                        Integer stockQuantity = erpInventory.getStockQuantity();
//                        Integer lockQuantity = erpInventory.getLockQuantity();
//                        stockQuantity = stockQuantity - count;
//                        lockQuantity = lockQuantity + count;
//                        ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                        erpInventoryHistory.setWarehouseId(history.getSkuStockId());
//                        erpInventoryHistory.setProductId(history.getProductId());
//                        erpInventoryHistory.setSkuStockId(history.getSkuStockId());
//                        erpInventoryHistory.setSourceType(SourceTypeEnums.activityApproved.getCode());
//                        erpInventoryHistory.setSourceId(history.getActivityId());
//                        erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                        erpInventoryHistory.setChangeQuantity(-count);
//                        erpInventoryHistory.setAfterQuantity(stockQuantity);
//                        erpInventoryHistory.setUnitId(unit);
//                        erpInventoryHistory.setCreateTime(new Date());
//                        erpInventoryHistory.setLockBeforeQuantity(erpInventory.getLockQuantity());
//                        erpInventoryHistory.setLockChangeQuantity(count);
//                        erpInventoryHistory.setLockAfterQuantity(lockQuantity);
//                        erpInventoryHistory.setWarehouseId(erpInventory.getWarehouseId());
//                        updateInventoryHistoryList.add(erpInventoryHistory);
//                        erpInventory.setLockQuantity(lockQuantity);
//                        erpInventory.setStockQuantity(stockQuantity);
//                        updateInventoryList.add(erpInventory);
//                    }
//                    //处理rfid表相关
//                    oSubWarehouses=this.updateRefidRelated(history);
//                }
//                if (updateInventoryHistoryList != null && updateInventoryHistoryList.size() > 0){
//                    iErpInventoryHistoryService.saveBatch(updateInventoryHistoryList);
//                }
//               if (updateInventoryList != null && updateInventoryList.size() > 0){
//                   iErpInventoryService.updateBatchById(updateInventoryList);
//               }
//               if(oSubWarehouses!=null){
//                   SubInventorModel subInventorModel;
//                   for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet())
//                   {
//                       subInventorModel = oitem.getValue();
//                       subInventoryHandler.updateSubInventoryAndCreateHistory(
//                               subInventorModel.getWarehouseId(),
//                               subInventorModel.getWarehouseSubId(),
//                               subInventorModel.getProductId(),
//                               subInventorModel.getSkuStockId(),
//                               SourceTypeEnums.activityApproved.getCode(),
//                               shopActivity.getId(),
//                               "",
//                               subInventorModel.getUnitId(),
//                               subInventorModel.getProductType(),
//                               -subInventorModel.getQty().intValue(),
//                               subInventorModel.getQty().intValue(),
//                               null);
//
//                   }
//               }
//
//            }
//            b = true;
//        }catch (Exception e){
//            throw new RuntimeException();
//        }
//        return b;
//    }
    public boolean activityAudit(ShopActivity shopActivity) {
        boolean b;
        try {
            Map<String, SubInventorModel> oSubWarehouses;
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            this.updateById(shopActivity);
            if (ActivityAuditStatusEnums.approved.getCode().equals(shopActivity.getAuditStatus())) {
                List<ShopActivityHistoryModel> shopActivityHistoryModels = baseMapper.getShopActivityHistoryModel(shopActivity.getId());
                shopActivityHistoryModels.removeAll(Collections.singleton(null));
                int intQty;
                for (ShopActivityHistoryModel oItem : shopActivityHistoryModels) {
                    intQty = oItem.getCount();
                    inventoryHandler.updateInventoryAndCreateHistory(oItem.getWarehouseId(), oItem.getProductId(), oItem.getSkuStockId(),
                            SourceTypeEnums.activityApproved.getCode(), shopActivity.getId(), "",
                            0L, oItem.getProductType(), -intQty, intQty, 0);
                    //处理rfid表相关
                    oSubWarehouses = this.updateRefidRelated(oItem);

                    if (oSubWarehouses != null) {
                        SubInventorModel subInventorModel;
                        for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                            subInventorModel = oitem.getValue();
                            subInventoryHandler.updateSubInventoryAndCreateHistory(
                                    subInventorModel.getWarehouseId(),
                                    subInventorModel.getWarehouseSubId(),
                                    subInventorModel.getProductId(),
                                    subInventorModel.getSkuStockId(),
                                    SourceTypeEnums.activityApproved.getCode(),
                                    shopActivity.getId(),
                                    "",
                                    subInventorModel.getUnitId(),
                                    subInventorModel.getProductType(),
                                    -subInventorModel.getQty().intValue(),
                                    subInventorModel.getQty().intValue(),
                                    0);

                        }
                    }
                }


            }
            b = true;
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            throw e;
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }
        return b;
    }

    public Map<String, SubInventorModel> updateRefidRelated(ShopActivityHistoryModel model) {
        Map<String, SubInventorModel> map = new HashMap<>();
        try {
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            ShopActivitySku shopActivitySku = shopActivitySkuService.getById(model.getActivitySkuId());
            List<ErpWarehouseProducts> erpWarehouseProductsList;
            ErpWarehouseProducts erpWarehouseProducts;
            Date now = new Date();
            ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts;
            SubInventorModel subInventorModel;

            String SubWarehouseKey;
            erpWarehouseProductsList = erpWarehouseProductsService.getByProductInfoStatus(model.getWarehouseId(), model.getProductId(), shopActivitySku.getSkuStockId(), WarehouseProductsStatusEnum.TO_SALE.getCode());
            for (int i = 0; i < shopActivitySku.getCount(); i++) {
                erpWarehouseProducts = erpWarehouseProductsList.get(i);
                Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "精选活动审核通过(原)", RfidStatusLogOperateTypeEnum.ACTIVITY.getCode(), shopActivitySku.getId().toString());
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.LOCKED.getCode());
                erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.ACTIVITY.getCode());
                erpWarehouseProducts.setUpdateTime(now);
                erpWarehouseProductsService.updateById(erpWarehouseProducts);
                this.rfidStatusLogTools.save(erpWarehouseProducts, "精选活动审核通过(新)", RfidStatusLogOperateTypeEnum.SALE.getCode(), shopActivitySku.getId().toString(), logId);
                shopActivitySkuWarehouseProducts = new ShopActivitySkuWarehouseProducts();
                shopActivitySkuWarehouseProducts.setActivityProductId(shopActivitySku.getActivityProductId());
                shopActivitySkuWarehouseProducts.setActivitySkuId(shopActivitySku.getId());
                shopActivitySkuWarehouseProducts.setWarehouseProductsId(erpWarehouseProducts.getId());
                shopActivitySkuWarehouseProducts.setStatus(ActivityStatusEnum.TO_BE_SALES.getCode());
                shopActivitySkuWarehouseProductsService.save(shopActivitySkuWarehouseProducts);
                SubWarehouseKey = erpWarehouseProducts.getSubwarehouseKey();
                subInventorModel = map.get(SubWarehouseKey);
                if (subInventorModel == null) {
                    subInventorModel = new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                            erpWarehouseProducts.getProductId(), erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(), erpWarehouseProducts.getProductType());
                    map.put(SubWarehouseKey, subInventorModel);
                } else {
                    subInventorModel.setQty(subInventorModel.getQty() + 1);
                }
            }

        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            throw e;
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }
        return map;
    }

    @Override
    @DLock(key = CacheKeyConstant.STOCK_LOCK)
    public boolean activityOffShelf(ShopActivity shopActivity) {
        boolean b;
        try {
            Map<String, SubInventorModel> oSubWarehouses = new HashMap<>();
            Integer LockQty;
            this.updateById(shopActivity);
            List<ShopActivityHistoryModel> shopActivityHistoryModels = baseMapper.getShopActivityHistoryModel(shopActivity.getId());
            shopActivityHistoryModels.removeAll(Collections.singleton(null));
            for (ShopActivityHistoryModel oItem : shopActivityHistoryModels) {
//                Integer stockQuantity = erpInventory.getStockQuantity();
//                Integer lockQuantity = erpInventory.getLockQuantity();
//                stockQuantity = stockQuantity + count;
//                lockQuantity = lockQuantity - count;
                LockQty = oItem.getSurplusStock();
                if (LockQty > 0) {
                    inventoryHandler.updateInventoryAndCreateHistory(oItem.getWarehouseId(), oItem.getProductId(), oItem.getSkuStockId(),
                            SourceTypeEnums.activityOffShelf.getCode(), shopActivity.getId(), "",
                            0L, oItem.getProductType(), LockQty, -LockQty, 0);
                }
                //更新rfid表
                this.updateRfidProduct(oItem.getActivitySkuId(), oSubWarehouses);
            }
            SubInventorModel subInventorModel;
            for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                subInventorModel = oitem.getValue();
                subInventoryHandler.updateSubInventoryAndCreateHistory(
                        subInventorModel.getWarehouseId(),
                        subInventorModel.getWarehouseSubId(),
                        subInventorModel.getProductId(),
                        subInventorModel.getSkuStockId(),
                        SourceTypeEnums.activityOffShelf.getCode(),
                        shopActivity.getId(),
                        "",
                        subInventorModel.getUnitId(),
                        subInventorModel.getProductType(),
                        subInventorModel.getQty().intValue(),
                        -subInventorModel.getQty().intValue(),
                        0);

            }

            /*if(oSubWarehouses!=null) {
                SubInventorModel subInventorModel;
                for (Map.Entry<String, SubInventorModel> oitem : oSubWarehouses.entrySet()) {
                    subInventorModel = oitem.getValue();
                    subInventoryHandler.updateSubInventoryAndCreateHistory(
                            subInventorModel.getWarehouseId(),
                            subInventorModel.getWarehouseSubId(),
                            subInventorModel.getProductId(),
                            subInventorModel.getSkuStockId(),
                            SourceTypeEnums.activityApproved.getCode(),
                            shopActivity.getId(),
                            "",
                            subInventorModel.getUnitId(),
                            subInventorModel.getProductType(),
                            -subInventorModel.getQty().intValue(),
                            subInventorModel.getQty().intValue(),
                            null);

                }
            }*/

            b = true;
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
            throw e;
        }
        return b;
    }

    public void updateRfidProduct(Long activitySkuId, Map<String, SubInventorModel> map) {
        try {
            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            ErpWarehouseProducts erpWarehouseProducts;
            Date now = new Date();
            //获取所有帮顶该活动规格商品的rfid商品
            String SubWarehouseKey;
            SubInventorModel subInventorModel;
            List<ShopActivitySkuWarehouseProducts> shopActivitySkuWarehouseProductsList = shopActivitySkuWarehouseProductsService.getListByActivityId(activitySkuId);
            for (ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts : shopActivitySkuWarehouseProductsList) {
                if (shopActivitySkuWarehouseProducts.getStatus() == ActivityStatusEnum.TO_BE_SALES.getCode().intValue()) {
                    shopActivitySkuWarehouseProducts.setStatus(ActivityStatusEnum.SOLD_OUT.getCode());
                    shopActivitySkuWarehouseProductsService.updateById(shopActivitySkuWarehouseProducts);
                    erpWarehouseProducts = erpWarehouseProductsService.getById(shopActivitySkuWarehouseProducts.getWarehouseProductsId());
                    if ((erpWarehouseProducts.getWarehouseProductType() == WarehouseProductTypeEnum.SECKILL.getCode().intValue() ||
                            erpWarehouseProducts.getWarehouseProductType() == WarehouseProductTypeEnum.ACTIVITY.getCode().intValue()) &&
                            erpWarehouseProducts.getStatus() == WarehouseProductsStatusEnum.LOCKED.getCode().intValue()) {
                        Long logId = rfidStatusLogTools.save(erpWarehouseProducts, "活动下架(原)", RfidStatusLogOperateTypeEnum.ACTIVITY.getCode(), activitySkuId.toString());
                        erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
                        erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
                        erpWarehouseProducts.setUpdateTime(now);
                        erpWarehouseProductsService.updateById(erpWarehouseProducts);
                        rfidStatusLogTools.save(erpWarehouseProducts, "活动下架(新)", RfidStatusLogOperateTypeEnum.ACTIVITY.getCode(), activitySkuId.toString(), logId);
                        SubWarehouseKey = erpWarehouseProducts.getSubwarehouseKey();
                        subInventorModel = map.get(SubWarehouseKey);
                        if (subInventorModel == null) {
                            subInventorModel = new SubInventorModel(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getWarehouseSubId(),
                                    erpWarehouseProducts.getProductId(), erpWarehouseProducts.getSkuStockId(), 1L, erpWarehouseProducts.getUnitId(), erpWarehouseProducts.getProductType());
                            map.put(SubWarehouseKey, subInventorModel);
                        } else {
                            subInventorModel.setQty(subInventorModel.getQty() + 1);
                        }
                    } else {
                        throw new RuntimeException("编号为：" + erpWarehouseProducts.getProductId() + " 的活动商品状态异常");
                    }

                }


            }
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
        } finally {
            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
            logger.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
        }
    }

    @Override
    public ShopActivity getBySkuId(Long skuId) {
        return baseMapper.getBySkuId(skuId);
    }

    @Override
    public ShopActivity getByAcProductId(Long acProductId) {
        return baseMapper.getByAcProductId(acProductId);
    }

    @Override
    public int getTotalCount() {
        LambdaQueryWrapper<ShopActivity> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopActivity::getAuditStatus, ActivityAuditStatusEnums.approved.getCode());
        lqw.eq(ShopActivity::getStatus, ShopActivityStatusEnums.IN_PROGRESS.getCode());
        return super.count(lqw);
    }

    @Override
    public void doCopyActivity(ShopActivity activity) {
        ShopActivity haveShopActivity = super.getOne(new LambdaQueryWrapper<ShopActivity>()
                .ne(ShopActivity::getStatus, ShopActivityStatusEnums.THE_END.getCode())
                .ne(ShopActivity::getAuditStatus, ActivityAuditStatusEnums.failPassAudit.getCode())
                .orderByDesc(ShopActivity::getEndTime).last("limit 1"));
        Date lastDate = new Date();
        if (haveShopActivity != null) {
            lastDate = haveShopActivity.getEndTime();
        }
        Date newDate = (DateUtils.ceiling(lastDate, Calendar.DATE));

        //复制新建精选活动
        ShopActivity shopActivity = new ShopActivity();
        shopActivity.setTitle(activity.getTitle());
        shopActivity.setLogo(activity.getLogo());
        shopActivity.setBigPic(activity.getBigPic());
        shopActivity.setPcBigPic(activity.getPcBigPic());
        shopActivity.setStatus(ShopActivityStatusEnums.NOT_START.getCode());
        shopActivity.setSort(0L);
        shopActivity.setCreateTime(new Date());
        shopActivity.setBeginTime(newDate);
        shopActivity.setEndTime(DateUtils.ceiling(newDate, Calendar.DATE));
        shopActivity.setAuditStatus(ActivityAuditStatusEnums.toBeReviewed.getCode());
        super.save(shopActivity);

        List<ShopActivityProduct> activityProductList = shopActivityProductService.list(new LambdaQueryWrapper<ShopActivityProduct>()
                .eq(ShopActivityProduct::getActivityId, activity.getId()));

        //复制新建活动商品
        if (activityProductList != null && activityProductList.size() > 0) {
            for (ShopActivityProduct activityProduct : activityProductList) {
                ShopActivityProduct shopActivityProduct = new ShopActivityProduct();
                shopActivityProduct.setProductId(activityProduct.getProductId());
                shopActivityProduct.setActivityId(shopActivity.getId());
                shopActivityProduct.setCreateTime(new Date());
                shopActivityProduct.setSort(0);
                shopActivityProduct.setWarehouseType(activityProduct.getWarehouseType());
                shopActivityProduct.setShelfStatus(ProductPublishStatus.ON_SALE.getCode());
                shopActivityProductService.save(shopActivityProduct);

                List<ShopActivitySku> shopActivitySkuList = shopActivitySkuService.list(new LambdaQueryWrapper<ShopActivitySku>()
                        .eq(ShopActivitySku::getActivityProductId, activityProduct.getId()));

                //复制新建活动商品规格库存
                if (shopActivitySkuList != null && shopActivitySkuList.size() > 0) {
                    for (ShopActivitySku shopActivitySku : shopActivitySkuList) {
                        ShopActivitySku activitySku = new ShopActivitySku();
                        activitySku.setActivityProductId(shopActivityProduct.getId());
                        activitySku.setSkuStockId(shopActivitySku.getSkuStockId());
                        activitySku.setCount(0);
                        activitySku.setSurplusStock(0);
                        activitySku.setLimitCount(shopActivitySku.getLimitCount());
                        activitySku.setSort(0);
                        activitySku.setCreateTime(new Date());
                        activitySku.setPrice(shopActivitySku.getPrice());
                        shopActivitySkuService.save(activitySku);
                        if (activityProduct.getShowPriceSkuId().equals(shopActivitySku.getId())) {
                            shopActivityProduct.setShowPriceSkuId(activitySku.getId());
                            shopActivityProductService.updateById(shopActivityProduct);
                        }

                        List<ShopActivitySkuWarehouse> activitySkuWarehouseList = shopActivitySkuWarehouseService.list(new LambdaQueryWrapper<ShopActivitySkuWarehouse>()
                                .eq(ShopActivitySkuWarehouse::getActivitySkuId, shopActivitySku.getId()));
                        //复制分配把库存关联信息
                        if (activitySkuWarehouseList != null && activitySkuWarehouseList.size() > 0) {
                            for (ShopActivitySkuWarehouse activitySkuWarehouse : activitySkuWarehouseList) {
                                ShopActivitySkuWarehouse shopActivitySkuWarehouse = new ShopActivitySkuWarehouse();
                                shopActivitySkuWarehouse.setActivitySkuId(activitySku.getId());
                                shopActivitySkuWarehouse.setWarehouseId(activitySkuWarehouse.getWarehouseId());
                                shopActivitySkuWarehouse.setCount(0);
                                shopActivitySkuWarehouse.setCreateTime(new Date());
                                shopActivitySkuWarehouseService.save(shopActivitySkuWarehouse);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public int getProductStockIsZero(Long id) {
        return baseMapper.getProductStockIsZero(id);
    }

    /**
     * 检查该活动是否存在下架商品
     * @param shopActivityId 精选活动id
     * @return
     */
    @Override
    public Boolean checkProductPublishStatus(Long shopActivityId) {
        ArrayList<Integer> codeList = new ArrayList<>();
        List<ShopActivityProduct> list = shopActivityProductService.lambdaQuery()
                .eq(ShopActivityProduct::getActivityId, shopActivityId)
                .list();
        for (ShopActivityProduct item : list) {
            ShopActivitySku activitySku = shopActivitySkuService.getById(item.getShowPriceSkuId());

            Integer statusCode = shopProductDetailMapper.getProductPublishStatus(
                    item.getProductId(),
                    activitySku.getSkuStockId(),
                    item.getWarehouseType());
            codeList.add(statusCode);
        }
        return codeList.contains(ProductPublishStatus.OFF_SALE.getCode());
    }
}
