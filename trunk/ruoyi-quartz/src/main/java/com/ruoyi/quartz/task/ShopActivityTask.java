package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.SeckillActivityStatusEnums;
import com.ruoyi.common.enums.ShopActivityStatusEnums;
import com.ruoyi.shop.domain.ShopActivity;
import com.ruoyi.shop.service.IShopActivityService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 精选活動定時任務
 *
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("ActivityTask")
public class ShopActivityTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(ShopActivityTask.class);

    private final IShopActivityService iShopActivityService;


    /**
     * 查詢所有 非結束 非暫停 的秒殺活動
     * 1、未開啟：判斷是否到了開始時間，是則將狀態改為已開始
     * 2、已開始：判斷是否到了結束時間，是則將狀態改為已結束
     */
    public void changeStatus() {

        LOGGER.info("====================ShopActivityTask begin==========================");

        List<ShopActivity> updateList = new ArrayList<>();
//        Long before = System.currentTimeMillis();

        LambdaQueryWrapper<ShopActivity> queryCondition = new LambdaQueryWrapper<>();
//        queryCondition.ne(ShopActivity::getStatus, SeckillActivityStatusEnums.THE_END.getCode());
        queryCondition.ne(ShopActivity::getStatus, SeckillActivityStatusEnums.STOP.getCode());
        queryCondition.ne(ShopActivity::getStatus, SeckillActivityStatusEnums.THE_END.getCode());
        queryCondition.ne(ShopActivity::getStatus,SeckillActivityStatusEnums.OFF_SHELF.getCode());
        queryCondition.eq(ShopActivity::getAuditStatus,ActivityAuditStatusEnums.approved.getCode());

//        LambdaQueryWrapper<ShopActivity> backedLqw = new LambdaQueryWrapper<>();
//        backedLqw.ne(ShopActivity::getStatus, SeckillActivityStatusEnums.STOP.getCode());
//        backedLqw.ne(ShopActivity::getStatus,SeckillActivityStatusEnums.OFF_SHELF.getCode());
//        backedLqw.eq(ShopActivity::getAuditStatus,ActivityAuditStatusEnums.approved.getCode());
//        List<ShopActivity> shopActivityBackedList = this.iShopActivityService.list(backedLqw);

        List<ShopActivity> shopActivityList = this.iShopActivityService.list(queryCondition);

        for (ShopActivity shopActivity : shopActivityList) {
            try {
                    // beginTime: 2019-11-06 12:02:01   now: 2019-11-06 12:12:12
                    if (shopActivity.getBeginTime().getTime() <= System.currentTimeMillis() &&
                            shopActivity.getEndTime().getTime() >= System.currentTimeMillis() &&
                            shopActivity.getAuditStatus() == ActivityAuditStatusEnums.approved.getCode().intValue()) {
                        shopActivity.setStatus(ShopActivityStatusEnums.IN_PROGRESS.getCode());
                        updateList.add(shopActivity);
                    }else if (shopActivity.getEndTime().getTime() < System.currentTimeMillis() &&
                            shopActivity.getAuditStatus() == ActivityAuditStatusEnums.approved.getCode().intValue()){
                        shopActivity.setStatus(ShopActivityStatusEnums.THE_END.getCode());
                        iShopActivityService.activityOffShelf(shopActivity);
//                        updateList.add(shopActivity);
                    } else {
                        shopActivity.setStatus(ShopActivityStatusEnums.NOT_START.getCode());
                        updateList.add(shopActivity);
                    }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }

        //更新状态
        if (!updateList.isEmpty()) {
            this.iShopActivityService.updateBatchById(updateList, updateList.size());
        }
//        //流水
//        LambdaQueryWrapper<ShopActivity> lqw = new LambdaQueryWrapper<>();
//        lqw.eq(ShopActivity::getStatus,ShopActivityStatusEnums.THE_END.getCode());
//        lqw.eq(ShopActivity::getAuditStatus,ActivityAuditStatusEnums.approved.getCode());
//        List<ShopActivity> allBackShopActivity = iShopActivityService.list(lqw);
//        allBackShopActivity.removeAll(backedActivity);
//        try {
//            CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
//            LOGGER.info("加锁成功:" + CacheKeyConstant.STOCK_LOCK);
//            for (ShopActivity activity : allBackShopActivity) {
//                List<ErpInventoryHistory> updateInventoryHistoryList = new ArrayList<>();
//                List<ErpInventory> updateInventoryList = new ArrayList<>();
//                List<ShopActivityHistoryModel> shopActivityHistoryModels = shopActivityMapper.getShopActivityHistoryModel(activity.getId());
//                shopActivityHistoryModels.removeAll(Collections.singleton(null));
//                for (ShopActivityHistoryModel history : shopActivityHistoryModels) {
//                    LambdaQueryWrapper<ErpInventory> lqwErpInventory = new LambdaQueryWrapper<>();
//                    lqwErpInventory.eq(ErpInventory::getProductId, history.getProductId());
//                    if (history.getSkuStockId() != null) {
//                        lqwErpInventory.eq(ErpInventory::getSkuStockId, history.getSkuStockId());
//                    }
//                    lqwErpInventory.eq(ErpInventory::getWarehouseId, history.getWarehouseId());
//                    ErpInventory erpInventory = iErpInventoryService.getOne(lqwErpInventory);
//                    if (erpInventory != null) {
//                        Integer count = history.getSurplusStock();
//                        Long unit = erpInventory.getUnitId();
//                        Integer stockQuantity = erpInventory.getStockQuantity();
//                        Integer lockQuantity = erpInventory.getLockQuantity();
//                        stockQuantity = stockQuantity + count;
//                        lockQuantity = lockQuantity - count;
//                        ErpInventoryHistory erpInventoryHistory = new ErpInventoryHistory();
//                        erpInventoryHistory.setWarehouseId(history.getSkuStockId());
//                        erpInventoryHistory.setProductId(history.getProductId());
//                        erpInventoryHistory.setSkuStockId(history.getSkuStockId());
//                        erpInventoryHistory.setSourceType(SourceTypeEnums.activityBacked.getCode());
//                        erpInventoryHistory.setSourceId(history.getActivityId());
//                        erpInventoryHistory.setBeforeQuantity(erpInventory.getStockQuantity());
//                        erpInventoryHistory.setChangeQuantity(count);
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
//                    //更新rfid表
//                    this.updateRfidProduct(history.getActivitySkuId());
//                }
//                if (updateInventoryHistoryList != null && updateInventoryHistoryList.size() > 0) {
//                    iErpInventoryHistoryService.saveBatch(updateInventoryHistoryList);
//                }
//                if (updateInventoryList != null && updateInventoryList.size() > 0) {
//                    iErpInventoryService.updateBatchById(updateInventoryList);
//                }
//
//            }
//        } catch (Exception e) {
//            LOGGER.info(e.getMessage(), e);
//        } finally {
//            CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
//            LOGGER.info("返回解锁:" + CacheKeyConstant.STOCK_LOCK);
//        }

//        LOGGER.info("====================ShopActivityTask end==========================");
//        LambdaQueryWrapper<ShopActivity> activityLambdaQueryWrapper = new LambdaQueryWrapper<>();
//        activityLambdaQueryWrapper.eq(ShopActivity::getStatus, SeckillActivityStatusEnums.STOP.getCode());
//        activityLambdaQueryWrapper.eq(ShopActivity::getStatus,SeckillActivityStatusEnums.OFF_SHELF.getCode());
//        activityLambdaQueryWrapper.ne(ShopActivity::getAuditStatus,ActivityAuditStatusEnums.approved.getCode());
//        List<ShopActivity> activities = iShopActivityService.list(activityLambdaQueryWrapper);
//        for (ShopActivity a : activities){
//            a.setStatus(SeckillActivityStatusEnums.NOT_START.getCode());
//        }
//        iShopActivityService.updateBatchById(activities);
    }

//    public void updateRfidProduct(Long activitySkuId) {
//        try {
//            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            LOGGER.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            ErpWarehouseProducts erpWarehouseProducts = null;
//            Date now = new Date();
//            //获取所有帮顶该活动规格商品的rfid商品
//            List<ShopActivitySkuWarehouseProducts> shopActivitySkuWarehouseProductsList = shopActivitySkuWarehouseProductsService.getListByActivityId(activitySkuId);
//            for (ShopActivitySkuWarehouseProducts shopActivitySkuWarehouseProducts : shopActivitySkuWarehouseProductsList) {
//                //判断rfid表是否已生成订单，生成订单则不处理，未生成则将状态改为待销售并且类型改为普通商品
//                if (!shopOrderWarehouseProductsService.checkWarehouseProducts(shopActivitySkuWarehouseProducts.getWarehouseProductsId())) {
//                    erpWarehouseProducts = erpWarehouseProductsService.getById(shopActivitySkuWarehouseProducts.getWarehouseProductsId());
//                    Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "精选活动下架(定时任务)(原)", RfidStatusLogOperateTypeEnum.ACTIVITY.getCode(), activitySkuId.toString());
//                    erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
//                    erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
//                    erpWarehouseProducts.setUpdateTime(now);
//                    erpWarehouseProductsService.updateById(erpWarehouseProducts);
//                    this.rfidStatusLogTools.save(erpWarehouseProducts, "精选活动下架(定时任务)(新)", RfidStatusLogOperateTypeEnum.ACTIVITY.getCode(), activitySkuId.toString(), logId);
//                    shopActivitySkuWarehouseProductsService.removeById(shopActivitySkuWarehouseProducts.getId());
//                }
//            }
//        } catch (Exception e) {
//            LOGGER.info(e.getMessage(), e);
//        } finally {
//            CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            LOGGER.info("返回解锁:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//        }
//    }

}
