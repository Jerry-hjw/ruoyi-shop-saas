package com.ruoyi.pay.sdk.dhjt.core;

import cn.hutool.core.bean.BeanUtil;
import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.pay.sdk.dhjt.model.request.DhjtCommonRequest;
import com.ruoyi.pay.sdk.dhjt.util.DhjtSignatureUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class DhjtComponent {

    private final static Logger logger = LoggerFactory.getLogger(DhjtComponent.class);

    private static final int HTTP_CONNECT_TIME_OUT = 60;
    private static final int HTTP_READ_TIME_OUT = 60;

    protected String generateSignature(Object request, String secretKey) {
        // 获取验签映射集
        Map<String, String> map = DhjtSignatureUtil.getSignatureMap(request);
        return DhjtSignatureUtil.generateSignature(map, secretKey);
    }

    protected String generateParam(Object request) {
        String result = "";
        try{
            result = DhjtSignatureUtil.generateParam(BeanUtil.beanToMap(request));
        }catch (Exception e){
            logger.error(e.getMessage(), e);
        }
        // 获取验签映射集
        return result;
    }

    protected void checkParams(DhjtCommonRequest request) {
        if (request.getVersion().isEmpty()) {
            throw new RuntimeException("参数错误，版本号不能为空");
        }
        if (request.getRequestTimestamp().isEmpty()) {
            throw new RuntimeException("参数错误，请求时间不能为空");
        }
        if (request.getInstMid().isEmpty()) {
            throw new RuntimeException("参数错误，业务类型不能为空");
        }
        if (request.getTid() == null) {
            throw new RuntimeException("参数错误，终端号不能为空");
        }
        if (request.getMid().isEmpty()) {
            throw new RuntimeException("参数错误，商户号不能为空");
        }
        if (request.getMsgType().isEmpty()) {
            throw new RuntimeException("参数错误，交易类型不能为空");
        }
    }

    public String postToChannel(String url, Map<String, Object> formData) {
        logger.info("---------------request url:" + url);
        logger.info("--------------- request parameter:" + formData);
        String resp;
        try {
            resp = HttpRequest.post(url).contentType(HttpRequest.CONTENT_TYPE_FORM, HttpRequest.CHARSET_UTF8)
                    .form(formData, HttpRequest.CHARSET_UTF8)
                    .trustAllCerts().trustAllHosts()
                    .connectTimeout(HTTP_CONNECT_TIME_OUT * 1000)
                    .readTimeout(HTTP_READ_TIME_OUT * 1000).body();
            logger.info("---------------response parameter:" + resp);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException("连接渠道超时,请重试");
        }
        return resp;
    }
}
