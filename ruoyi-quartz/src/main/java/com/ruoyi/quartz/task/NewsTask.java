package com.ruoyi.quartz.task;

/**
 * 街市消息定時任務
 *
 * @author haojun.wu
 */
/*
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("NewsTask")
public class NewsTask {

    private static Logger LOGGER = LoggerFactory.getLogger(NewsTask.class);

    */
/*private final ICmsNewsService cmsNewsService;*//*


    */
/**
     * 查詢所有 非結束 非暫停 的街市消息
     * 1、未開啟：判斷是否到了開始時間，是則將狀態改為已開始
     * 2、已開始：判斷是否到了結束時間，是則將狀態改為已結束
     *//*

    public void changeStatus() {

        List<CmsNews> updateList = new ArrayList<>();

        LambdaQueryWrapper<CmsNews> queryCondition = new LambdaQueryWrapper<>();
        queryCondition.ne(CmsNews::getStatus, NewsEnums.THE_END.getCode());
        queryCondition.ne(CmsNews::getStatus, NewsEnums.STOP.getCode());

        List<CmsNews> cmsNewsList = this.cmsNewsService.list(queryCondition);
        NewsEnums newsEnums;
        for (CmsNews news : cmsNewsList) {
            try {
                newsEnums = NewsEnums.convert(news.getStatus());
                switch (newsEnums) {
                    case NOT_START: {
                        // beginTime: 2019-11-06 12:02:01   now: 2019-11-06 12:12:12
                        if (news.getBeginTime().getTime() < System.currentTimeMillis()) {
                            news.setStatus(NewsEnums.IN_PROGRESS.getCode());
                            updateList.add(news);
                        }
                        break;
                    }
                    case IN_PROGRESS: {
                        // endTime: 2019-11-06 12:15:00   now: 2019-11-06 12:15:30
                        if (news.getEndTime().getTime() < System.currentTimeMillis()) {
                            news.setStatus(NewsEnums.THE_END.getCode());
                            updateList.add(news);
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
            this.cmsNewsService.updateBatchById(updateList, updateList.size());
        }

    }

}
*/
