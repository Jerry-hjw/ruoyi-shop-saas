package com.ruoyi.pay.sdk.fas.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.pay.sdk.fas.config.FasConfig;
import com.ruoyi.pay.sdk.fas.model.CommonBean;
import com.ruoyi.pay.sdk.fas.model.FasVerifyResponse;
import com.ruoyi.pay.sdk.fas.util.AES;
import com.ruoyi.pay.sdk.fas.util.CommonUtil;
import com.ruoyi.pay.sdk.fas.util.TransUtil;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.UUID;

@Component
public class FasApi {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private FasConfig fasConfig;

    @Autowired
    private ISysConfigService sysConfigService;

    public FasVerifyResponse trans106(String userName, String bankcard, String idcard) throws Exception {
//        String merchkey = "__REDACTED_KEY__";
//        String merchkey = __REDACTED_SECRET__);
        logger.info("---------------FasApi trans106 Begin---------------");
        logger.info("---------------request parameter:" + userName + "-----" + bankcard + "------" + idcard + "------");
        String merchkey = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.FAS_SECRET_KEY);
        AES aes = new AES(merchkey.getBytes(), merchkey.length());
        CommonBean trans = new CommonBean();
        trans.setTranscode("106");
        trans.setVersion("0100");
        trans.setOrdersn(UUID.randomUUID().toString().replaceAll("-", ""));
        trans.setDsorderid(System.currentTimeMillis() + "");
        // 使用相应的商户号即可
//        trans.setMerchno("0000000000036500");
//        trans.setMerchno(fasConfig.getMerchantNo());
        String merchanNo = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.FAS_MERCHANT_NUMBER);
        trans.setMerchno(merchanNo);
        trans.setUsername(aes.encrypt(userName));
        trans.setBankcard(aes.encrypt(bankcard));
        trans.setIdtype("01");
        trans.setIdcard(aes.encrypt(idcard));

        TransUtil tu = new TransUtil();
        byte[] request = tu.packet(trans, merchkey);
        // URL换成相应的环境 即可
//		String response = CommonUtil.post("http://__REDACTED_IP__/jxdata/api/auth/jm/execute.do", request);
//        String response = CommonUtil.post(fasConfig.getBankUrl(), request);
        String bankUrl = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.FAS_VERIFICATION_BANK_URL);
        logger.info("---------------FasApi request parameter:" + StringUtils.toEncodedString(request, Charset.forName("UTF-8")));
        String response = CommonUtil.post(bankUrl, request);
        if (StringUtils.isEmpty(response)) {
            return null;
        }
        logger.info("---------------FasApi response:" + JSON.toJSONString(response));
        logger.info("---------------request trans106 End---------------");
        return JSON.parseObject(response, FasVerifyResponse.class);
    }

    public FasVerifyResponse trans106ByDifferentCardType(String userName, String bankcard, String idcard,String cardType) throws Exception {
//        String merchkey = "__REDACTED_KEY__";
//        String merchkey = __REDACTED_SECRET__);
        logger.info("---------------FasApi trans106ByDifferentCardType Begin---------------");
        logger.info("---------------request parameter:" + userName + "-----" + bankcard + "------" + idcard + "------");
        String merchkey = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.FAS_SECRET_KEY);
        AES aes = new AES(merchkey.getBytes(), merchkey.length());
        CommonBean trans = new CommonBean();
        trans.setTranscode("106");
        trans.setVersion("0100");
        trans.setOrdersn(UUID.randomUUID().toString().replaceAll("-", ""));
        trans.setDsorderid(System.currentTimeMillis() + "");
        // 使用相应的商户号即可
//        trans.setMerchno("0000000000036500");
//        trans.setMerchno(fasConfig.getMerchantNo());
        String merchanNo = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.FAS_MERCHANT_NUMBER);
        trans.setMerchno(merchanNo);
        trans.setUsername(aes.encrypt(userName));
        trans.setBankcard(aes.encrypt(bankcard));
        trans.setIdtype(cardType);
        trans.setIdcard(aes.encrypt(idcard));

        TransUtil tu = new TransUtil();
        byte[] request = tu.packet(trans, merchkey);
        // URL换成相应的环境 即可
//		String response = CommonUtil.post("http://__REDACTED_IP__/jxdata/api/auth/jm/execute.do", request);
//        String response = CommonUtil.post(fasConfig.getBankUrl(), request);
        String bankUrl = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.FAS_VERIFICATION_BANK_URL);
        logger.info("---------------FasApi trans106ByDifferentCardType request parameter:" + StringUtils.toEncodedString(request, Charset.forName("UTF-8")));
        String response = CommonUtil.post(bankUrl, request);
        if (StringUtils.isEmpty(response)) {
            return null;
        }
        logger.info("---------------FasApi trans106ByDifferentCardType response:" + JSON.toJSONString(response));
        logger.info("---------------request trans106ByDifferentCardType End---------------");
        return JSON.parseObject(response, FasVerifyResponse.class);
    }

}
