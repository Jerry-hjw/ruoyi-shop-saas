package com.ruoyi.pay.sdk.fas.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.fas.model.CommonBean;
import com.ruoyi.pay.sdk.fas.model.FasVerifyResponse;
import com.ruoyi.pay.sdk.fas.util.AES;
import com.ruoyi.pay.sdk.fas.util.CommonUtil;
import com.ruoyi.pay.sdk.fas.util.TransUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FasApiDemo {

//    @Autowired
//    private FasConfig fasConfig;

    public static FasVerifyResponse trans106(String userName, String bankcard, String idcard) throws Exception {
        String merchkey = "__REDACTED_KEY__";
//        String merchkey = __REDACTED_SECRET__);
        AES aes = new AES(merchkey.getBytes(), merchkey.length());
        CommonBean trans = new CommonBean();
        trans.setTranscode("106");
        trans.setVersion("0100");
        trans.setOrdersn(UUID.randomUUID().toString().replaceAll("-", ""));
        trans.setDsorderid(System.currentTimeMillis() + "");
        // 使用相应的商户号即可
        trans.setMerchno("0000000000036500");
//        trans.setMerchno(fasConfig.getMerchantNo());
        trans.setUsername(aes.encrypt(userName));
        trans.setBankcard(aes.encrypt(bankcard));
        trans.setIdtype("01");
        trans.setIdcard(aes.encrypt(idcard));

        TransUtil tu = new TransUtil();
        byte[] request = tu.packet(trans, merchkey);
        // URL换成相应的环境 即可
		String response = CommonUtil.post("http://__REDACTED_IP__:9003/jxdata/api/auth/jm/execute.do", request);
//        String response = CommonUtil.post(fasConfig.getBankUrl(), request);
        if (StringUtils.isEmpty(response)) {
            return null;
        }
        return JSON.parseObject(response, FasVerifyResponse.class);
    }

    public static void main(String[] args)  throws Exception {
        String merchkey = "__REDACTED_KEY__";
        AES aes = new AES(merchkey.getBytes(), merchkey.length());
        System.out.println(aes.decrypt("AHwjAPqD/ctRvQkMpTcG/E8qLXb7QQz4B3F1lkLznSU="));
        System.out.println(aes.decrypt("A6ZZQPny7xtAYC9qcyG1gQ=="));
        System.out.println(aes.decrypt("RI3Qb6g0mfN1Pv0ZUeWbReRbTh9RaWRIqGDTihtYnks="));
//        System.out.println(JSON.toJSONString(FasApiDemo.trans106("__REDACTED_NAME__", "__REDACTED_BANK_CARD__", "__REDACTED_ID_CARD__")));
    }
}
