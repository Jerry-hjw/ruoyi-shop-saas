package com.ruoyi.shop.thread;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.utils.appNotify.AppNofityUtils;
import com.ruoyi.shop.model.NotifyTokenModel;
import com.ruoyi.shop.utils.ApplicationContextUtil;
import com.ruoyi.system.service.ISysConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class SendAppNoticeThread implements Runnable{

    private static final Logger logger = LoggerFactory.getLogger(SendAppNoticeThread.class);
    private String msg ;
    private List<NotifyTokenModel> userMap ;
    private Long productId;
    private Integer warehouseType;
    private String  platformType;
    private String  orderSn;
    private Integer messageType;

    public SendAppNoticeThread(){

    }

    public SendAppNoticeThread(String msg, Integer messageType, List<NotifyTokenModel> userMap, Long productId, Integer warehouseType, String shopType, String  orderSn) {
        this.msg = msg;
        this.userMap = userMap;
        this.productId = productId;
        this.warehouseType = warehouseType;
        this.platformType = shopType;
        this.orderSn = orderSn;
        this.messageType = messageType;
    }


    @Override
    public void run() {
        sendAppNotify();
    }

    private void sendAppNotify() {
        ISysConfigService sysConfigService = ApplicationContextUtil.getContext().getBean(ISysConfigService.class);
        try {
            String isSend = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_IS_SEND);
            String projectId = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_PRODUCT_ID);
            String password = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_PASSWORD);
            String url = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_URL1);
            String url2 = sysConfigService.getByTypeKeyAndConfigKey(SystemConfigConstant.APP_NOFITY_SETTING, SystemConfigConstant.APP_NOFITY_URL2);

            String content = this.msg;
            if(platformType != null){
                if(platformType.equals("CN")){
                    content = "国内商城："+content;
                }else if(platformType.equals("HK")){
                    content = "海外商城："+content;
                }else if(platformType.equals("SG")) {
                    content = "新加坡商城：" + content;
                }else if(platformType.equals("PNH")) {
                    content = "金边商城：" + content;
                }
            }

            if (!"1".equals(isSend)) {
                return;
            }

            if (userMap.isEmpty()) {
                return;
            }
            JSONObject paramsJson;
            JSONArray jsonArray;
            for (NotifyTokenModel obj : userMap){
                jsonArray = new JSONArray();
                if(obj.getId() != null){
                    Map<String, Object> para = new HashMap<>();
                    para.put("Key", "userId");
                    para.put("Value", obj.getId());
                    jsonArray.add(para);
                }

                if(productId != null){
                    Map<String, Object> para = new HashMap<>();
                    para.put("Key", "productId");
                    para.put("Value", productId);
                    jsonArray.add(para);
                }

                if(warehouseType != null){
                    Map<String, Object> para = new HashMap<>();
                    para.put("Key", "warehouseType");
                    para.put("Value", warehouseType);
                    jsonArray.add(para);
                }

                if(platformType != null){
                    Map<String, Object> para = new HashMap<>();
                    para.put("Key", "platformType");
                    para.put("Value", platformType);
                    jsonArray.add(para);
                }

                if(orderSn != null){
                    Map<String, Object> para = new HashMap<>();
                    para.put("Key", "orderSn");
                    para.put("Value", orderSn);
                    jsonArray.add(para);
                }

                if(messageType != null){
                    Map<String, Object> para = new HashMap<>();
                    para.put("Key", "messageType");
                    para.put("Value", messageType);
                    jsonArray.add(para);
                }

                paramsJson = new JSONObject();
                paramsJson.put("DeviceToken", obj.getDeviceToken());
                logger.info("Message===============" + content);
                paramsJson.put("Message", Base64.getEncoder().encodeToString(content.getBytes()));
                paramsJson.put("CustomParas",jsonArray);
                if (obj.getDeviceType() == 2){
                    paramsJson.put("MessageType", "1");
                }
                logger.info("send Msg param " + paramsJson);

                if (obj.getDeviceType() == 1){
                    AppNofityUtils.sendMsg(url2, paramsJson, projectId, password);
                }else {
                    AppNofityUtils.sendMsg(url, paramsJson, projectId, password);
                }
            }
        } catch (Exception e) {
            logger.info(e.getMessage(), e);
        }
    }

}
