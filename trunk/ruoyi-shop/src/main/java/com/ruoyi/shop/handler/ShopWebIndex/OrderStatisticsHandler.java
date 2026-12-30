package com.ruoyi.shop.handler.ShopWebIndex;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.model.OrderStaticModel;
import com.ruoyi.shop.model.WebIndexModel;
import com.ruoyi.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 订单统计
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class OrderStatisticsHandler {

    private final static Logger LOGGER = LoggerFactory.getLogger(OrderStatisticsHandler.class);

    private final IShopOrderService orderService;

    public WebIndexModel run(WebIndexModel webIndexModel, String startDate, String endDate) throws Exception {
        int payment = OrderStatusEnum.PAYMENTED.getCode();
        int shipped = OrderStatusEnum.SHIPPED.getCode();
        int received = OrderStatusEnum.RECEIVED.getCode();
        int success = OrderStatusEnum.SUCCESS.getCode();
        List<Integer> statusList = Arrays.asList(payment, shipped, received, success);
        String today = DateUtils.dateTimeNow(DateUtils.YYYY_MM_DD) + " 23:59:59";
        String monthStart = DateUtils.getMonthStart();
        String monthEnd = DateUtils.getMonthEnd();
        String lastMonthStart = DateUtils.getLastMonthStart();
        String lastMonthEnd = DateUtils.getLastMonthEnd();
        String monday = DateUtils.getMondayOfThisWeek() + " 00:00:00";
        String lastMonday = DateUtils.getMondayOfLastWeek() + " 00:00:00";
        String lastSunday = DateUtils.getSunDayOfLastWeek() + " 23:59:59";

        // 月订单总数、月订单总数同比上月
        int lastMonthOrder = this.getOrderTotal(lastMonthStart, lastMonthEnd);
        int monthOrder = this.getOrderTotal(monthStart, monthEnd);
        String monthOrderCompare = this.calculateCompareWithPrevious(new BigDecimal(String.valueOf(monthOrder)), new BigDecimal(String.valueOf(lastMonthOrder)));

        // 周订单总数、周订单总数同比上周
        int weekOrder = this.getOrderTotal(monday, today);
        int lastWeekOrder = this.getOrderTotal(lastMonday, lastSunday);
        String weekOrderCompare = this.calculateCompareWithPrevious(new BigDecimal(String.valueOf(weekOrder)), new BigDecimal(String.valueOf(lastWeekOrder)));

        // 月销售总额、月销售总额同比上月
        BigDecimal monthSaleAmount = this.getOrderAmountTotal(monthStart, monthEnd, statusList);
        BigDecimal lastMonthSaleAmount = this.getOrderAmountTotal(lastMonthStart, lastMonthEnd, statusList);
        String monthSaleAmountCompare = this.calculateCompareWithPrevious(monthSaleAmount, lastMonthSaleAmount);

        // 周销售总额、周销售总额同比上周
        BigDecimal weekSaleAmount = this.getOrderAmountTotal(monday, today, statusList);
        BigDecimal lastWeekSaleAmount = this.getOrderAmountTotal(lastMonday, lastSunday, statusList);
        String weekSaleAmountCompare = this.calculateCompareWithPrevious(weekSaleAmount, lastWeekSaleAmount);

        webIndexModel.setOrderStatic(this.getOrderStaticModel(startDate, endDate));
        webIndexModel.setMonthOrder(monthOrder);
        webIndexModel.setMonthOrderCompare(monthOrderCompare + "%");
        webIndexModel.setWeekOrder(weekOrder);
        webIndexModel.setWeekOrderCompare(weekOrderCompare + "%");
        webIndexModel.setMonthSaleAmount(monthSaleAmount);
        webIndexModel.setMonthSaleAmountCompare(monthSaleAmountCompare + "%");
        webIndexModel.setWeekSaleAmount(weekSaleAmount);
        webIndexModel.setWeekSaleAmountCompare(weekSaleAmountCompare + "%");
        return webIndexModel;
    }

    /**
     * 订单统计
     */
    public List<OrderStaticModel> getOrderStaticModel(String startDate, String endDate) throws Exception {
        List<String> dates = DateUtils.getMiddleDate(startDate, endDate);
        return orderService.getOrderStaticModel(dates);
    }

    private int getOrderTotal(String beginTime, String endTime) {
        QueryWrapper<ShopOrder> lqw = new QueryWrapper<>();
        lqw.eq("delete_status", 0);
        lqw.ge("create_time", beginTime);
        lqw.lt("create_time", endTime);
        lqw.notIn("status", Arrays.asList(OrderStatusEnum.CANCEL.getCode(), OrderStatusEnum.PENDING_PAYMENT.getCode(),OrderStatusEnum.REFUNDED_MONEY.getCode()));
        return this.orderService.count(lqw);
    }

    private BigDecimal getOrderAmountTotal(String beginTime, String endTime, List<Integer> statusList) {
        /*QueryWrapper<ShopOrder> lqw = new QueryWrapper<>();
        lqw.eq("delete_status", 0);
        lqw.ge("create_time", beginTime);
        lqw.lt("create_time", endTime);
        if (statusList != null && statusList.size() > 0) {
            lqw.in(true, "status", statusList);
        }
        lqw.select("IFNULL(SUM(total_amount),0) AS totalSaleAmount ");*/
         Map<String, Object> map = orderService.getOrderAmountTotal(beginTime,endTime,statusList);
        return new BigDecimal(String.valueOf(map.get("todayAmount")));
    }

    /**
     * （本月订单总数 - 上月订单总数）/ 上月订单总数 * 100%（保留2位小数）
     * （本月销售总额 - 上月销售总额）/ 上月销售总额 * 100%（保留2位小数）
     */
    private String calculateCompareWithPrevious(BigDecimal current, BigDecimal previous) {
        if (current == null || current.signum() < 1 || previous == null || previous.signum() < 1) {
            return "0";
        }
        return current
                .subtract(previous)
                .divide(previous, 2, BigDecimal.ROUND_HALF_UP)
                .multiply(new BigDecimal(100))
                .toString();
    }

}
