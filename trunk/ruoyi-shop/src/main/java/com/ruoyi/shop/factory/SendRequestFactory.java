package com.ruoyi.shop.factory;

import com.ruoyi.shop.feign.DoSendRequestService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @description: 请求service工厂
 * @author: genlin.Li
 * @create: 2023-04-23 10:28
 **/
@Component
public class SendRequestFactory {

    @Resource
    private  Map<String, DoSendRequestService> map = new ConcurrentHashMap<>(16);

    public  DoSendRequestService doSendRequestService(String serviceType) {
        return map.get(serviceType);
    }

}
