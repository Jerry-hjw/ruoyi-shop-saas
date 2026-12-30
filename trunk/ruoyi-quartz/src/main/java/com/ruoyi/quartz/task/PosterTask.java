package com.ruoyi.quartz.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.cms.domain.CmsPosterNews;
import com.ruoyi.cms.service.ICmsPosterNewsService;
import com.ruoyi.common.enums.PosterStatusEnums;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 首頁海報定時任務
 *
 * @author haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("PosterTask")
public class PosterTask {

    private static Logger LOGGER = LoggerFactory.getLogger(PosterTask.class);

    private final ICmsPosterNewsService iCmsPosterNewsService;

    /**
     * 查詢所有 非結束 非暫停 的街市消息
     * 1、未開啟：判斷是否到了開始時間，是則將狀態改為已開始
     * 2、已開始：判斷是否到了結束時間，是則將狀態改為已結束
     */
    public void changeStatus() {

        List<CmsPosterNews> updateList = new ArrayList<>();

        LambdaQueryWrapper<CmsPosterNews> queryCondition = new LambdaQueryWrapper<>();
        queryCondition.ne(CmsPosterNews::getStatus, PosterStatusEnums.THE_END.getCode());
        queryCondition.ne(CmsPosterNews::getStatus, PosterStatusEnums.STOP.getCode());

        List<CmsPosterNews> posterList = this.iCmsPosterNewsService.list(queryCondition);
        PosterStatusEnums posterStatusEnums;
        for (CmsPosterNews poster : posterList) {
            try {
                posterStatusEnums = PosterStatusEnums.convert(poster.getStatus());
                switch (posterStatusEnums) {
                    case NOT_START: {
                        // beginTime: 2019-11-06 12:02:01   now: 2019-11-06 12:12:12
                        if (poster.getBeginTime().getTime() < System.currentTimeMillis()) {
                            poster.setStatus(PosterStatusEnums.IN_PROGRESS.getCode());
                            updateList.add(poster);
                        }
                        break;
                    }
                    case IN_PROGRESS: {
                        // endTime: 2019-11-06 12:15:00   now: 2019-11-06 12:15:30
                        if (poster.getEndTime().getTime() < System.currentTimeMillis()) {
                            poster.setStatus(PosterStatusEnums.THE_END.getCode());
                            updateList.add(poster);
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
            this.iCmsPosterNewsService.updateBatchById(updateList, updateList.size());
        }

    }

}
