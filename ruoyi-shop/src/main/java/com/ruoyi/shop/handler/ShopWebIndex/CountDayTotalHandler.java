package com.ruoyi.shop.handler.ShopWebIndex;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.WebIndexModel;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 统计：日总数
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class CountDayTotalHandler {

    private final static Logger LOGGER = LoggerFactory.getLogger(CountDayTotalHandler.class);

    private final IShopOrderService orderService;

    public WebIndexModel run(WebIndexModel webIndexModel) {

        String todayStart = DateUtils.dateTimeNow(DateUtils.YYYY_MM_DD)+" 00:00:00";
        String todayEnd = DateUtils.dateTimeNow(DateUtils.YYYY_MM_DD) + " 23:59:59";
        String yesterdayStrat = DateUtils.getYesterdayDate()+" 00:00:00";
        String yesterdayEnd = DateUtils.getYesterdayDate() + " 23:59:59";




        List<Integer> statusList = new ArrayList<>();
        statusList.add(OrderStatusEnum.PAYMENTED.getCode());
        statusList.add(OrderStatusEnum.SHIPPED.getCode());
        statusList.add(OrderStatusEnum.RECEIVED.getCode());
        statusList.add(OrderStatusEnum.SUCCESS.getCode());
        QueryWrapper<ShopOrder> lqw = new QueryWrapper<>();
        //QueryWrapper<ShopOrderReturnApply> lqw2 = new QueryWrapper<>();

        // 今日订单总数：当日状态不是已取消的订单总数
        lqw.eq("delete_status",0);
        lqw.in(true, "status", statusList);
        lqw.ge(true,"create_time", todayStart);
        lqw.le(true,"create_time", todayEnd);
        Integer todayOrder = orderService.count(lqw);
        webIndexModel.setTodayOrder(todayOrder);

        // 今日销售总额：当日状态为：待发货、已发货、已收货、已完成的订单支付总额
        /*lqw = new QueryWrapper<>();
        lqw.eq("delete_status",0);
        lqw.ge(true,"create_time", today + " 00:00:00");
        lqw.le(true,"create_time", today + " 23:59:59");
        lqw.in(true, "status", statusList);
        lqw.select("IFNULL(sum(pay_amount),0) as todaySaleAmount ");*/
        Map<String, Object> map = orderService.getOrderAmountTotal(todayStart, todayEnd, statusList);
        BigDecimal todaySaleAmount = new BigDecimal(String.valueOf(map.get("todayAmount")));
        webIndexModel.setTodaySaleAmount(todaySaleAmount);

        // 昨日销售总额：昨天状态为：待发货、已发货、已收货、已完成的订单支付总额
        /*lqw = new QueryWrapper<>();
        lqw.eq("delete_status",0);
        lqw.ge(true,"create_time", ye);
        lqw.le(true,"create_time", yesterday + " 23:59:59");
        lqw.in(true, "status", statusList);
        lqw.select("IFNULL(sum(pay_amount),0) as yesterdaySaleAmount ");*/
        map = orderService.getOrderAmountTotal(yesterdayStrat,yesterdayEnd,statusList);
        BigDecimal yesterdaySaleAmount = new BigDecimal(String.valueOf(map.get("todayAmount")));
        webIndexModel.setYesterdaySaleAmount(yesterdaySaleAmount);
        return webIndexModel;
    }

}
