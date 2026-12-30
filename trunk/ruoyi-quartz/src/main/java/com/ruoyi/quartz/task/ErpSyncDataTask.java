package com.ruoyi.quartz.task;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.common.enums.ErpSyncDataStatusEnums;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.model.ErpSyncDataModel;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.shop.factory.SendRequestFactory;
import com.ruoyi.shop.feign.DoSendRequestService;
import io.jsonwebtoken.lang.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 多平台同步数据
 * @author: genlin.Li
 * @create: 2023-04-21 11:28
 **/
@Component("ErpSyncDataTask")
@Slf4j
public class ErpSyncDataTask {


    @Autowired
    private  IErpSyncDataService iErpSyncDataService;

    @Value("${common.platformType:HK}")
    private String platformType;

    @Autowired
    private  SendRequestFactory sendRequestFactory;


    /**
     * 定时任务时刻执行同步任务
     */
    public void autoErpSyncData() {
        log.info("=============autoErpSyncData Task begin===================");
        if (!Constants.CENTER_ABBREVIATION.equals(platformType)) {
            log.info("=============autoErpSyncData Task end===================");
            return;
        }
        //找出待同步的数据
        ErpSyncDataModel queryForm =  new ErpSyncDataModel();
        queryForm.setStatus(ErpSyncDataStatusEnums.NOT_SYNC.getCode());
        List<ErpSyncDataModel> list = iErpSyncDataService.getErpSyncDataList(queryForm);
        if (Collections.isEmpty(list)) {
            log.info("=============autoErpSyncData Task end===================");
            return;
        }
        //剔除旧数据
        List<ErpSyncDataModel> updateList = new ArrayList<>();
        if (list.size() > 1) {
            for (int i = 0; i < list.size()-1; i++) {
                for (int j = list.size()-1; j > i; j--) {
                    if (list.get(i).getSyncType().equals(list.get(j).getSyncType())
                            && list.get(i).getSyncDataId().equals(list.get(j).getSyncDataId())
                            && StringUtils.isNotNull(list.get(i).getSyncTime())
                            && list.get(i).getSyncTime().getTime() > list.get(i).getChangeTime().getTime()) {
                        updateList.add(list.get(i));
                    }
                }
            }
        }
        if (updateList.size() > 0) {
            Iterator<ErpSyncDataModel> iterator = list.iterator();
            if (iterator.hasNext()) {
                if (updateList.contains(iterator.next())) {
                    iterator.remove();
                }
            }
            List<ErpSyncData> collect = updateList.stream().map(item -> item.setStatus(ErpSyncDataStatusEnums.SYNC_FINISH.getCode())).collect(Collectors.toList());
            iErpSyncDataService.updateBatchById(collect);
        }

        //待同步数据 -> 调用api
        for (ErpSyncDataModel data : list) {
            try {
                DoSendRequestService service = sendRequestFactory.doSendRequestService(data.getSyncType().toString());
                service.doSendRequest(data);
            } catch (Exception e) {
                log.error("定时任务同步异常:", e);
            }
        }
        log.info("=============autoErpSyncData Task end===================");
    }

}
