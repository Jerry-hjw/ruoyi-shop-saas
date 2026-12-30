package com.ruoyi.quartz.task;

import com.ruoyi.common.enums.ShopAdvertisementStatusEnums;
import com.ruoyi.shop.domain.ShopAdvertisement;
import com.ruoyi.shop.service.IShopAdvertisementService;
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
 * 商城广告上线定時任務
 *
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("ShopAdvertisementTask")
public class ShopAdvertisementTask {

    private static Logger LOGGER = LoggerFactory.getLogger(ShopAdvertisementTask.class);

    private final IShopAdvertisementService iShopAdvertisementService;

    /**
     * 查詢所有 非結束 非暫停 的秒殺活動時間段
     * 1、正常：判斷是否到了開始時間，是則將狀態改為正常
     * 2、關閉：判斷是否到了結束時間，是則將狀態改為關閉
     */
    public void changeStatus() {

        LOGGER.info("====================ShopAdvertisementTask begin==========================");

        List<ShopAdvertisement> updateList = new ArrayList<>();

        List<ShopAdvertisement> shopAdvertisements = this.iShopAdvertisementService.list();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        for (ShopAdvertisement shopAdvertisement : shopAdvertisements) {
            try {
                Integer endTime = Integer.valueOf(simpleDateFormat.format(shopAdvertisement.getEndTime()).replace("-",""));
                Integer beginTime = Integer.valueOf(simpleDateFormat.format(shopAdvertisement.getBeginTime()).replace("-",""));
                Integer nowTime = Integer.valueOf(simpleDateFormat.format(new Date()).replace("-",""));
                // beginTime:  12:02:01   now:  12:12:12
                if (beginTime < nowTime && endTime > nowTime) {
                    shopAdvertisement.setStatus(ShopAdvertisementStatusEnums.IN_PROGRESS.getCode());
                    updateList.add(shopAdvertisement);
                }else {
                    shopAdvertisement.setStatus(ShopAdvertisementStatusEnums.THE_END.getCode());
                    updateList.add(shopAdvertisement);
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }

        if (!updateList.isEmpty()) {
            this.iShopAdvertisementService.updateBatchById(updateList, updateList.size());
        }

        LOGGER.info("====================ShopAdvertisementTask end==========================");
    }

}
