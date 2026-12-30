package com.ruoyi.quartz.task;

import com.ruoyi.RuoYiApplication;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.erp.service.IErpSyncDataService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-04-21 17:49
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(classes = RuoYiApplication.class)
@Slf4j
public class ErpSyncDataTaskTest {

    @Resource
    ErpSyncDataTask erpSyncDataTask;

    @Resource
    private IErpSyncDataService erpSyncDataService;

    /*@Test
    public void testTask() {
        erpSyncDataTask.autoErpSyncData();

    }*/

    @Test
    public void testLog() {
        String name = "xiaoli";
        log.info("日志打印：{}",name);

    }

    @Test
    public void test3() {
      //  doSendRequest();
    }

    @Test
    public void testUpdate() {
        erpSyncDataService.lambdaUpdate()
                .eq(ErpSyncData::getId, 4)
                .set(ErpSyncData::getStatus, 1)
                .set(ErpSyncData::getSyncTime, new Date()).update();
    }
}
