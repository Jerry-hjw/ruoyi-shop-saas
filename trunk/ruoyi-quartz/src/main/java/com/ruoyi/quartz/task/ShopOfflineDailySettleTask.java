package com.ruoyi.quartz.task;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.domain.ShopOfflineDailySettle;
import com.ruoyi.shop.domain.ShopOfflineDailySettleDetail;
import com.ruoyi.shop.handler.OfflineDailySettleHandler;
import com.ruoyi.shop.model.ShopPayTypeModel;
import com.ruoyi.shop.model.ShopPayTypeReportModel;
import com.ruoyi.shop.model.ex.ShopOrderProductExModel;
import com.ruoyi.shop.service.IShopOfflineDailySettleDetailService;
import com.ruoyi.shop.service.IShopOfflineDailySettleService;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Component("ShopOfflineDailySettleTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ShopOfflineDailySettleTask {
    private static Logger log = LoggerFactory.getLogger(ShopOfflineDailySettleTask.class);
    private final IShopOrderService shopOrderService;
    private final IShopOfflineDailySettleService shopOfflineDailySettleService;
    private final IShopOfflineDailySettleDetailService shopOfflineDailySettleDetailService;
    private final OfflineDailySettleHandler offlineDailySettleHandler;

    /**
     * 记得要先跑  OrderCashDailySettlementTask和 OrderDailySettlementTask
     */
    public void shopOfflineDailySettle() {
        log.info("====================shopOfflineDailySettle begin==========================");
        int type = 1;// 标记是定时任务生成报表
        offlineDailySettleHandler.settle(type, null);
        log.info("====================shopOfflineDailySettle end==========================");
    }
}
