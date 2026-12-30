package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.SeckillActivityStatusEnums;
import com.ruoyi.common.enums.SecondkillActivityTimeStatusEnums;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.shop.domain.ShopSecondkillActivity;
import com.ruoyi.shop.domain.ShopSecondkillActivityTime;
import com.ruoyi.shop.service.IShopSecondkillActivityService;
import com.ruoyi.shop.service.IShopSecondkillActivityTimeService;
import com.ruoyi.shop.service.impl.ShopSecondkillActivityServiceImpl;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 秒殺活動定時任務
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("SecondkillActivityTask")
public class SecondkillActivityTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(SecondkillActivityTask.class);

    private final IShopSecondkillActivityService iShopSecondkillActivityService;

    private final IShopSecondkillActivityTimeService iShopSecondkillActivityTimeService;

    private final ShopSecondkillActivityServiceImpl shopSecondkillActivityService;

    /**
     * 查詢所有 非結束 非暫停 的秒殺活動
     * 1、未開啟：判斷是否到了開始時間，是則將狀態改為已開始
     * 2、已開始：判斷是否到了結束時間，是則將狀態改為已結束
     */
    //
    public void changeStatus() {

        LOGGER.info("====================SecondkillActivityTask begin==========================");

        List<ShopSecondkillActivity> updateList = new ArrayList<>();
         Date now = new Date();

        LambdaQueryWrapper<ShopSecondkillActivity> queryCondition = new LambdaQueryWrapper<>();
//        queryCondition.ne(ShopSecondkillActivity::getStatus, SeckillActivityStatusEnums.THE_END.getCode());
        queryCondition.ne(ShopSecondkillActivity::getStatus, SeckillActivityStatusEnums.STOP.getCode());
        queryCondition.ne(ShopSecondkillActivity::getStatus, SeckillActivityStatusEnums.THE_END.getCode());
        queryCondition.ne(ShopSecondkillActivity::getStatus, SeckillActivityStatusEnums.OFF_SHELF.getCode());
        queryCondition.eq(ShopSecondkillActivity::getAuditStatus, ActivityAuditStatusEnums.approved.getCode());

        List<ShopSecondkillActivity> shopSecondkillActivityList = iShopSecondkillActivityService.list(queryCondition);

        for (ShopSecondkillActivity secondkillActivity : shopSecondkillActivityList) {
            try {
                // beginTime: 2019-11-06 12:02:01   now: 2019-11-06 12:12:12
                if (DateUtils.dateToInt(secondkillActivity.getBeginDate()) <= DateUtils.dateToInt(now)
                        && DateUtils.dateToInt(secondkillActivity.getEndDate()) >= DateUtils.dateToInt(now)
                        && secondkillActivity.getAuditStatus().equals(ActivityAuditStatusEnums.approved.getCode())
                        && (SeckillActivityStatusEnums.NOT_START.getCode().equals(secondkillActivity.getStatus()) || SeckillActivityStatusEnums.IN_PROGRESS.getCode().equals(secondkillActivity.getStatus()))) {
                    if (!SeckillActivityStatusEnums.IN_PROGRESS.getCode().equals(secondkillActivity.getStatus())){
                        secondkillActivity.setStatus(SeckillActivityStatusEnums.IN_PROGRESS.getCode());
                        updateList.add(secondkillActivity);
                    }
                    strartActivity(secondkillActivity);
                } else if (DateUtils.dateToInt(secondkillActivity.getEndDate()) < DateUtils.dateToInt(now) && secondkillActivity.getAuditStatus().equals(ActivityAuditStatusEnums.approved.getCode())) {
                    secondkillActivity.setStatus(SeckillActivityStatusEnums.THE_END.getCode());
                    shopSecondkillActivityService.activityOffShelf(secondkillActivity);
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }

//        for (ShopSecondkillActivity secondkillActivity : startActivity) {
//            for (ShopSecondkillActivityTime shopSecondkillActivityTime : shopSecondkillActivityTimeList) {
//                Integer beginTime = 000000;
//                Integer endTime = 000000;
//                if (shopSecondkillActivityTime.getEndTime() != null) {
//                    endTime = Integer.valueOf(simpleDateFormat.format(shopSecondkillActivityTime.getEndTime()).replace(":", ""));
//                }
//                if (shopSecondkillActivityTime.getBeginTime() != null) {
//                    beginTime = Integer.valueOf(simpleDateFormat.format(shopSecondkillActivityTime.getBeginTime()).replace(":", ""));
//                }
//                Integer nowTime = Integer.valueOf(simpleDateFormat.format(new Date()).replace(":", ""));
//                if (shopSecondkillActivityTime.getActivityId().equals(secondkillActivity.getId())) {
//                    if (shopSecondkillActivityTime.getActivityId().equals(secondkillActivity.getId()) && beginTime <= nowTime && endTime >= nowTime) {
//                        shopSecondkillActivityTime.setStatus(SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode());
//                    } else if (shopSecondkillActivityTime.getActivityId().equals(secondkillActivity.getId()) && endTime <= nowTime) {
//                        shopSecondkillActivityTime.setStatus(SecondkillActivityTimeStatusEnums.THE_END.getCode());
//                    } else {
//                        shopSecondkillActivityTime.setStatus(SecondkillActivityTimeStatusEnums.NOT_START.getCode());
//                    }
//                    updateActivityTimeList.add(shopSecondkillActivityTime);
//                }
//            }
//        }

        if (!updateList.isEmpty()) {
            this.iShopSecondkillActivityService.updateBatchById(updateList, updateList.size());
        }

        LOGGER.info("====================SecondkillActivityTask end==========================");
    }


    public void strartActivity(ShopSecondkillActivity secondkillActivity ){
        List<ShopSecondkillActivityTime> updateActivityTimeList = new ArrayList<>();
        LambdaQueryWrapper<ShopSecondkillActivityTime> queryCondition = new LambdaQueryWrapper<>();
        queryCondition.eq(ShopSecondkillActivityTime::getActivityId, secondkillActivity.getId());
        List<ShopSecondkillActivityTime> shopSecondkillActivityTimeList = this.iShopSecondkillActivityTimeService.list(queryCondition);

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss");
        for (ShopSecondkillActivityTime shopSecondkillActivityTime : shopSecondkillActivityTimeList) {
            int beginTime = 0;
            Integer endTime = 000000;
            if (shopSecondkillActivityTime.getEndTime() != null) {
                endTime = Integer.valueOf(simpleDateFormat.format(shopSecondkillActivityTime.getEndTime()).replace(":", ""));
            }
            if (shopSecondkillActivityTime.getBeginTime() != null) {
                beginTime = Integer.parseInt(simpleDateFormat.format(shopSecondkillActivityTime.getBeginTime()).replace(":", ""));
            }
            int nowTime = Integer.parseInt(simpleDateFormat.format(new Date()).replace(":", ""));
            if (shopSecondkillActivityTime.getActivityId().equals(secondkillActivity.getId()) && beginTime <= nowTime && endTime >= nowTime) {
                if (shopSecondkillActivityTime.getStatus()!=SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode()){
                    shopSecondkillActivityTime.setStatus(SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode());
                    updateActivityTimeList.add(shopSecondkillActivityTime);
                }


            } else if (shopSecondkillActivityTime.getActivityId().equals(secondkillActivity.getId()) && endTime <= nowTime) {
                if (shopSecondkillActivityTime.getStatus()!=SecondkillActivityTimeStatusEnums.THE_END.getCode()){
                    shopSecondkillActivityTime.setStatus(SecondkillActivityTimeStatusEnums.THE_END.getCode());
                    updateActivityTimeList.add(shopSecondkillActivityTime);
                }

            }
        }
        if (!updateActivityTimeList.isEmpty()) {
            this.iShopSecondkillActivityTimeService.updateBatchById(updateActivityTimeList, updateActivityTimeList.size());
        }
    }
//
//    public void updateRfidProduct(Long activitySkuId) {
//        try {
//            CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            LOGGER.info("加锁成功:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
//            ErpWarehouseProducts erpWarehouseProducts = null;
//            Date now = new Date();
//            //获取所有帮顶该活动规格商品的rfid商品
//            List<ShopSeckillSkuWarehouseProducts> shopActivitySkuWarehouseProductsList = shopSeckillSkuWarehouseProductsService.getListByActivityId(activitySkuId);
//            for (ShopSeckillSkuWarehouseProducts shopSeckillSkuWarehouseProducts : shopActivitySkuWarehouseProductsList) {
//                //判断rfid表是否已生成订单，生成订单则不处理，未生成则将状态改为待销售并且类型改为普通商品
//                if (!shopOrderWarehouseProductsService.checkWarehouseProducts(shopSeckillSkuWarehouseProducts.getWarehouseProductsId())) {
//                    erpWarehouseProducts = erpWarehouseProductsService.getById(shopSeckillSkuWarehouseProducts.getWarehouseProductsId());
//                    Long logId = this.rfidStatusLogTools.save(erpWarehouseProducts, "秒杀活动下架(定时任务)(原)", RfidStatusLogOperateTypeEnum.SECKILL.getCode(), activitySkuId.toString());
//                    erpWarehouseProducts.setUpdateTime(now);
//                    erpWarehouseProducts.setWarehouseProductType(WarehouseProductTypeEnum.COMMON.getCode());
//                    erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_SALE.getCode());
//                    erpWarehouseProductsService.updateById(erpWarehouseProducts);
//                    this.rfidStatusLogTools.save(erpWarehouseProducts, "秒杀活动下架(定时任务)(新)", RfidStatusLogOperateTypeEnum.SECKILL.getCode(), activitySkuId.toString(), logId);
//                    shopSeckillSkuWarehouseProductsService.removeById(shopSeckillSkuWarehouseProducts.getId());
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
