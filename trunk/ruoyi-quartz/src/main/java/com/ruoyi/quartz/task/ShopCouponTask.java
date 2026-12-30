package com.ruoyi.quartz.task;

import com.ruoyi.common.enums.ShopAdvertisementStatusEnums;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.shop.domain.ShopAdvertisement;
import com.ruoyi.shop.domain.ShopCouponHistory;
import com.ruoyi.shop.service.IShopAdvertisementService;
import com.ruoyi.shop.service.IShopCouponHistoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 商城广告上线定時任務
 *
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("ShopCouponTask")
public class ShopCouponTask {

    private static Logger LOGGER = LoggerFactory.getLogger(ShopCouponTask.class);

    private final IShopCouponHistoryService iShopCouponHistoryService;

    /**
     * 查詢所有 非結束 非暫停 的秒殺活動時間段
     * 1、正常：判斷是否到了開始時間，是則將狀態改為正常
     * 2、關閉：判斷是否到了結束時間，是則將狀態改為關閉
     */
    public void changeStatus() {

        LOGGER.info("====================ShopCouponTask begin==========================");

        List<ShopCouponHistory> updateList = new ArrayList<>();
        List<ShopCouponHistory> allCouponHistory = iShopCouponHistoryService.getAllShopCouponHistory();
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE,  -1);
        Date now = c.getTime();
        for (ShopCouponHistory shopCouponHistory : allCouponHistory){
            Date endTime = shopCouponHistory.getEndTime();
            if (now.compareTo(endTime) >= 0){
                shopCouponHistory.setUseStatus(2);
                updateList.add(shopCouponHistory);
            }
        }
        if (!updateList.isEmpty()) {
            this.iShopCouponHistoryService.updateBatchById(updateList, updateList.size());
        }

        LOGGER.info("====================ShopCouponTask end==========================");

    }

}
