package com.ruoyi.pay.sdk.easylink.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylink.model.request.ElPayRequest;
import com.ruoyi.pay.sdk.easylink.model.response.ElPayResponse;
import com.ruoyi.pay.sdk.easylink.util.SignatureUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.log4j.Logger;


/**
 * 跨境支付支付组件类
 *
 * @author Ben.
 */
public final class Pays extends ElComponent {

    private final Logger logger = Logger.getLogger(this.getClass());

    protected Pays(ElPay elPay) {
        super(elPay);
    }

    /**
     * __REDACTED_BRAND__支付
     *
     * @param url     请求地址
     * @param request __REDACTED_BRAND__支付请求对象
     * @return ElPayResponse对象
     */
    public ElPayResponse pay(String url, ElPayRequest request) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setAccessKey(this.generateSignature(request));
        // 3.发送报文至渠道
        String resp = this.postToChannel(url, SignatureUtil.beanToMap(request));
        if (StringUtils.isEmpty(resp)) {
            return null;
        } else {
            try {
                return JSON.parseObject(resp, ElPayResponse.class);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
                return null;
            }
        }
    }
}
