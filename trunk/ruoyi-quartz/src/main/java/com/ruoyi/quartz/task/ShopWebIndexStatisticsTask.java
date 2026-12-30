package com.ruoyi.quartz.task;

import com.ruoyi.shop.handler.ShopWebIndex.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 后台首页统计定时任务
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("ShopWebIndexStatisticsTask")
public class ShopWebIndexStatisticsTask {

    /**
     * 统计首页所需参数并设置到 redis
     */
    public void initStatistics() {

        // 统计：日总数
//        CountDayTotalHandler.run();

        // 统计：待处理事务
//        CountWaitingToDealWithTotalHandler.run();

        // 统计：商品总览
//        CountProductSummaryTotalHandler.run();

        // 统计：用户总览
//        CountMemberSummaryTotalHandler.run();

        // 统计：订单
//        OrderStatisticsHandler.run();

    }

}



