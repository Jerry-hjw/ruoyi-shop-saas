package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.enums.PosterStatusEnums;
import com.ruoyi.common.enums.SeckillActivityStatusEnums;
import com.ruoyi.common.enums.SecondkillActivityTimeStatusEnums;
import com.ruoyi.shop.domain.ShopSecondkillActivity;
import com.ruoyi.shop.domain.ShopSecondkillActivityTime;
import com.ruoyi.shop.service.IShopSecondkillActivityTimeService;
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
 *
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("SecondkillTimeActivityTask")
public class SecondkillActivityTimeTask {

    private static Logger LOGGER = LoggerFactory.getLogger(SecondkillActivityTimeTask.class);

    private final IShopSecondkillActivityTimeService iShopSecondkillActivityTimeService;

    /**
     * 查詢所有 非結束 非暫停 的秒殺活動時間段
     * 1、正常：判斷是否到了開始時間，是則將狀態改為正常
     * 2、關閉：判斷是否到了結束時間，是則將狀態改為關閉
     */
    public void changeStatus() {

        LOGGER.info("====================SecondkillActivityTimeTask begin==========================");

        List<ShopSecondkillActivityTime> updateList = new ArrayList<>();

        List<ShopSecondkillActivityTime> shopSecondkillActivityTimeList = this.iShopSecondkillActivityTimeService.getShopSecondkillActivityTime();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss");
        for (ShopSecondkillActivityTime shopSecondkillActivityTime : shopSecondkillActivityTimeList) {
            try {
                Integer endTime = Integer.valueOf(simpleDateFormat.format(shopSecondkillActivityTime.getEndTime()).replace(":",""));
                Integer beginTime = Integer.valueOf(simpleDateFormat.format(shopSecondkillActivityTime.getBeginTime()).replace(":",""));
                Integer nowTime = Integer.valueOf(simpleDateFormat.format(new Date()).replace(":",""));
                // beginTime:  12:02:01   now:  12:12:12
                if (beginTime < nowTime && endTime > nowTime) {
                    if (!shopSecondkillActivityTime.getStatus().equals(SecondkillActivityTimeStatusEnums.STOP.getCode())) {
                        shopSecondkillActivityTime.setStatus(SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode());
                        updateList.add(shopSecondkillActivityTime);
                    }
                }else {
                    shopSecondkillActivityTime.setStatus(SecondkillActivityTimeStatusEnums.THE_END.getCode());
                    updateList.add(shopSecondkillActivityTime);
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }

        if (!updateList.isEmpty()) {
            this.iShopSecondkillActivityTimeService.updateBatchById(updateList, updateList.size());
        }

        LOGGER.info("====================SecondkillActivityTimeTask end==========================");

    }

}
