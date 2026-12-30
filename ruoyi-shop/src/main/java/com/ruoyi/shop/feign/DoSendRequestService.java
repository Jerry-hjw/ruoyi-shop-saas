package com.ruoyi.shop.feign;

import com.ruoyi.model.ErpSyncDataModel;

/**
 * @description: 发送远程调用
 * @author: genlin.Li
 * @create: 2023-04-23 10:21
 **/
public interface DoSendRequestService {

    void doSendRequest(ErpSyncDataModel data );
}
