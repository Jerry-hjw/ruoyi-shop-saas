package com.ruoyi.quartz.task;

import com.ruoyi.shop.handler.OrderMonthSettlementTotalHandler;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("OrderMonthSettlementTotalTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OrderMonthSettlementTotalTask {

    private static Logger log = LoggerFactory.getLogger(OrderMonthSettlementTotalTask.class);

    private final OrderMonthSettlementTotalHandler orderMonthSettlementTotalHandler;

    public void orderMonthSettlementTotalTask() {
        log.info("====================orderMonthSettlementTotalTask begin==========================");
        orderMonthSettlementTotalHandler.handle();
        log.info("====================orderMonthSettlementTotalTask end==========================");
    }


}
