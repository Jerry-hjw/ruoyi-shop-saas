package com.ruoyi.quartz.task;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.ruoyi.common.enums.CommonIsStatus;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.OrderDailySettlementTotalHandler;
import com.ruoyi.shop.model.ShopDailySettlePayTypeModel;
import com.ruoyi.shop.model.ShopOrderDetail;
import com.ruoyi.shop.model.ShopOrderModel;
import com.ruoyi.shop.model.ShopPayTypeModel;
import com.ruoyi.shop.model.ex.ShopOrderProductExModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Component("OrderDailySettlementTotalTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OrderDailySettlementTotalTask {

    private static Logger log = LoggerFactory.getLogger(OrderDailySettlementTotalTask.class);

    private final OrderDailySettlementTotalHandler orderDailySettlementTotalHandler;

    public void orderDailySettlementTotalTask() {
        log.info("====================orderDailySettlementTotalTask begin==========================");
        orderDailySettlementTotalHandler.handle();
        log.info("====================orderDailySettlementTotalTask end==========================");
    }
}
