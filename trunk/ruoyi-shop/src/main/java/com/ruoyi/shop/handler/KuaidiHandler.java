package com.ruoyi.shop.handler;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.kuaidi100.KuaidiApi;
import com.ruoyi.kuaidi100.KuaidiApiConfig;
import com.ruoyi.kuaidi100.KuaidiApiConfigKit;
import com.ruoyi.kuaidi100.model.KuaidiModel;
import com.ruoyi.kuaidi100.model.KuaidiResponse;
import com.ruoyi.shop.domain.ShopExpressCompany;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.domain.ShopOrderDelivery;
import com.ruoyi.shop.model.ShopOrderDeliveryDetail;
import com.ruoyi.shop.service.IShopExpressCompanyService;
import com.ruoyi.shop.service.IShopOrderDeliveryService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class KuaidiHandler extends Handler {

    private final ISysConfigService sysConfigService;

    private final IShopExpressCompanyService shopExpressCompanyService;

    private final IShopOrderDeliveryService shopOrderDeliveryService;

    private KuaidiApiConfig kuaidiApiConfig;

    public void setConfig(){
        kuaidiApiConfig = KuaidiApiConfigKit.getQqPayApiConfig();
        if(kuaidiApiConfig == null){
            kuaidiApiConfig = KuaidiApiConfig.builder().key(sysConfigService.getConfigValueByConfigKey("onehundred.key")).customer(sysConfigService.getConfigValueByConfigKey("onehundred.customer")).build();
            KuaidiApiConfigKit.setThreadLocalQqPayApiConfig(kuaidiApiConfig);
        }
    }

    public List<KuaidiResponse> doPost(ShopOrder shopOrder,String orderAsc){
        setConfig();
        List<ShopOrderDelivery> shopOrderDeliveryList = shopOrderDeliveryService.getByOrderId(shopOrder.getId());
        List<KuaidiResponse> kuaidiResponseList = new ArrayList<>();
        KuaidiResponse response;
        ShopExpressCompany shopExpressCompany;
        for(ShopOrderDelivery shopOrderDelivery : shopOrderDeliveryList){
            if(StringUtils.isEmpty(shopOrderDelivery.getWaybillNumber())){
                continue;
            }

            JSONArray array = JSONArray.parseArray(shopOrderDelivery.getWaybillNumber());
            for (Object o : array) {
                JSONObject obj = (JSONObject) o;
                long expressCompanyID = Long.parseLong(obj.getString("id"));
                String expressSN = obj.getString("deliverySn").trim();

                if (expressCompanyID == 21) {
                    response = new KuaidiResponse();
                    response.setCom("qita");
                    response.setNu("快递公司：其他 快递单号：" +expressSN);
                    response.setMessage(expressSN);
                    kuaidiResponseList.add(response);
                    continue;
                }
                shopExpressCompany = shopExpressCompanyService.getById(expressCompanyID);
                if (!checkDeliverySn(expressSN)) {
                    response = new KuaidiResponse();
                    response.setCom(shopExpressCompany.getCompanyMark());
                    response.setNu("快递公司：" + shopExpressCompany.getCompanyName() + " 快递单号：" +expressSN);
                    response.setMessage("快递单号不正确");
                    kuaidiResponseList.add(response);
                    continue;
                }
                KuaidiModel model = KuaidiModel.builder()
                        .com(shopExpressCompany.getCompanyMark())
                        .num(expressSN)
                        .phone(shopOrder.getReceiverPhone())
                        .from("")
                        .to("")
                        .resultv2(0)
                        .show("0")
                        .order(orderAsc).build();
//                if ("qita".equals(model.getCom())) {
//                    response = new KuaidiResponse();
//                    response.setCom("qita");
//                    response.setNu("快递公司：" + shopExpressCompany.getCompanyName() + " 快递单号：" + model.getNum());
//                    response.setMessage(model.getNum());
//                    kuaidiResponseList.add(response);
//                    continue;
//                }
                String re = KuaidiApi.doPost(sysConfigService.getConfigValueByConfigKey("onehundred.query.url"), model.createSign(model, kuaidiApiConfig));

                response = JSONObject.parseObject(re, KuaidiResponse.class);
                response.setNu("快递公司：" + shopExpressCompany.getCompanyName() + " 快递单号：" + model.getNum());
                kuaidiResponseList.add(response);

            }
        }
        return kuaidiResponseList;
    }

    public Boolean checkDeliverySn(String deliverySn){
        String RIGHT_DELIVERYSN = "[A-Za-z0-9]{4,32}";
        //String NUM_DELIVERYSN = "^\\d{4,32}";
        if (deliverySn.matches(RIGHT_DELIVERYSN)) {
            return true;
        } else {
            return false;
        }
    }

    public List<KuaidiResponse> doPost(ShopOrderDeliveryDetail shopOrderDeliveryDetail, String orderAsc){
        setConfig();
        List<KuaidiResponse> kuaidiResponseList = new ArrayList<>();
        JSONArray array = JSONArray.parseArray(shopOrderDeliveryDetail.getWaybillNumber());
        for (Object o : array) {
            JSONObject obj = (JSONObject) o;
            if (StringUtils.isBlank(obj.getString("deliverySn"))
                || !checkDeliverySn(obj.getString("deliverySn"))) {
                continue;
            }
            KuaidiModel model = KuaidiModel.builder()
                    .com(shopExpressCompanyService.getById(Long.parseLong(obj.getString("id"))).getCompanyMark())
                    .num(obj.getString("deliverySn"))
                    .phone(shopOrderDeliveryDetail.getShopOrder().getReceiverPhone())
                    .from("")
                    .to("")
                    .resultv2(0)
                    .show("0")
                    .order(orderAsc).build();
            String re = KuaidiApi.doPost(sysConfigService.getConfigValueByConfigKey("onehundred.query.url"), model.createSign(model, kuaidiApiConfig));
            KuaidiResponse response = JSONObject.parseObject(re, KuaidiResponse.class);
            kuaidiResponseList.add(response);

        }
        return kuaidiResponseList;
    }

    public List<KuaidiResponse> getLogisticsInfo(String expressCompany, String expressNumber) {
        setConfig();
        List<KuaidiResponse> kuaidiResponseList = new ArrayList<>();
        List<ShopExpressCompany> companyList = shopExpressCompanyService.getByCompanyName(expressCompany);
        ShopExpressCompany shopExpressCompany;
        if (companyList.size()==0){
            throw new RuntimeException("快递公司："+expressCompany+"不存在");
        }
        shopExpressCompany=companyList.get(0);
        if (shopExpressCompany.getId()==21) {
            throw new RuntimeException("快递100不支持快递公司：其他");
        }

        if (!checkDeliverySn(expressNumber)) {
            throw new RuntimeException("快递单号："+expressNumber+"不正确");
        }
        /*if (expressNumber.length()<4||expressNumber.length()>32){
            throw new RuntimeException("快递单号："+expressNumber+"不正确");
        }*/
        KuaidiModel model = KuaidiModel.builder()
                .com(shopExpressCompany.getCompanyMark())
                .num(expressNumber)
                .from("")
                .to("")
                .resultv2(0)
                .show("0")
                .order("asc").build();
        String re = KuaidiApi.doPost(sysConfigService.getConfigValueByConfigKey("onehundred.query.url"), model.createSign(model, kuaidiApiConfig));
        KuaidiResponse response = JSONObject.parseObject(re, KuaidiResponse.class);
        kuaidiResponseList.add(response);
        return kuaidiResponseList;
    }

    public static void main(String[] args) {

    }

}
