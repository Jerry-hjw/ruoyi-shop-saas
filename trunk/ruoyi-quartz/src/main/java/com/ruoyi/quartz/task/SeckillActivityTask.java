package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.enums.PosterStatusEnums;
import com.ruoyi.common.enums.SeckillActivityStatusEnums;
import com.ruoyi.shop.domain.ShopSeckillActivity;
import com.ruoyi.shop.service.IShopSeckillActivityService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 秒殺活動定時任務
 *
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("SeckillActivityTask")
public class SeckillActivityTask {

    private static Logger LOGGER = LoggerFactory.getLogger(SeckillActivityTask.class);

    private final IShopSeckillActivityService iShopSeckillActivityService;

    /**
     * 查詢所有 非結束 非暫停 的秒殺活動
     * 1、未開啟：判斷是否到了開始時間，是則將狀態改為已開始
     * 2、已開始：判斷是否到了結束時間，是則將狀態改為已結束
     */
    public void changeStatus() {

        LOGGER.info("====================SeckillActivityTask begin==========================");

        List<ShopSeckillActivity> updateList = new ArrayList<>();

        LambdaQueryWrapper<ShopSeckillActivity> queryCondition = new LambdaQueryWrapper<>();
        queryCondition.ne(ShopSeckillActivity::getStatus, SeckillActivityStatusEnums.THE_END.getCode());
        queryCondition.ne(ShopSeckillActivity::getStatus, SeckillActivityStatusEnums.STOP.getCode());

        List<ShopSeckillActivity> shopSeckillActivityList = this.iShopSeckillActivityService.list(queryCondition);
        SeckillActivityStatusEnums seckillActivityStatusEnums;
        for (ShopSeckillActivity seckillActivity : shopSeckillActivityList) {
            try {
                seckillActivityStatusEnums = SeckillActivityStatusEnums.convert(seckillActivity.getStatus());
                switch (seckillActivityStatusEnums) {
                    case NOT_START: {
                        // beginTime: 2019-11-06 12:02:01   now: 2019-11-06 12:12:12
                        if (seckillActivity.getBeginTime().getTime() < System.currentTimeMillis()) {
                            seckillActivity.setStatus(SeckillActivityStatusEnums.IN_PROGRESS.getCode());
                            updateList.add(seckillActivity);
                        }
                        break;
                    }
                    case IN_PROGRESS: {
                        // endTime: 2019-11-06 12:15:00   now: 2019-11-06 12:15:30
                        if (seckillActivity.getEndTime().getTime() < System.currentTimeMillis()) {
                            seckillActivity.setStatus(PosterStatusEnums.THE_END.getCode());
                            updateList.add(seckillActivity);
                        }
                        break;
                    }
                    default:
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }

        if (!updateList.isEmpty()) {
            this.iShopSeckillActivityService.updateBatchById(updateList, updateList.size());
        }

        LOGGER.info("====================SeckillActivityTask end==========================");
    }

}
