package com.ruoyi.quartz.task;

import com.ruoyi.shop.handler.AllianceRebateMonthlySettleHandler;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 加盟商月结清算
 */
@Component("AllianceRebateMonthlySettleTask")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AllianceRebateMonthlySettleTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(AllianceRebateMonthlySettleTask.class);

    private final AllianceRebateMonthlySettleHandler settleHandler;

    public void handle() {

        LOGGER.info("====================AllianceRebateMonthlySettleTask handle begin==========================");

        this.settleHandler.settle();

        LOGGER.info("====================AllianceRebateMonthlySettleTask handle end==========================");

    }


}
