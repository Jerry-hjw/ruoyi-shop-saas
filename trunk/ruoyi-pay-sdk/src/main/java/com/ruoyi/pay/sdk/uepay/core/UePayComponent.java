package com.ruoyi.pay.sdk.uepay.core;
import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.pay.sdk.uepay.model.request.UeCommonRequest;
import com.ruoyi.pay.sdk.uepay.util.SignatureUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

public abstract class UePayComponent {
    public static final Logger logger = LoggerFactory.getLogger(UePayComponent.class);
    private static final int HTTP_CONNECT_TIME_OUT = 60;
    private static final int HTTP_READ_TIME_OUT = 60;

    protected String generateSignature(UeCommonRequest request, String secretKey) {
        // 获取验签映射集
        Map<String, String> map = SignatureUtil.getSignatureMap(request);
        Map<String, String> argumentsMap = SignatureUtil.getSignatureMap(request.getArguments());
        map.putAll(argumentsMap);
        return SignatureUtil.generateSignature(map, secretKey);
    }

    protected void checkParams(UeCommonRequest request) {
        if (request.getAppVersion().isEmpty()) {
            throw new RuntimeException("参数错误，版本号不能为空");
        }
        if (request.getAppSource().isEmpty()) {
            throw new RuntimeException("参数错误，请求来源不能为空");
        }
        if (request.getRequestType().isEmpty()) {
            throw new RuntimeException("参数错误，请求类型不能为空");
        }
        if (request.getArguments() == null) {
            throw new RuntimeException("参数错误，请求内容不能为空");
        }
        if (request.getMerchantNo().isEmpty()) {
            throw new RuntimeException("参数错误，商户号不能为空");
        }
        if (request.getTradeType().isEmpty()) {
            throw new RuntimeException("参数错误，交易类型不能为空");
        }
    }

    public String postToChannel(String url, String data) {
        logger.info("---------------request url:" + url);
        logger.info("---------------request parameter:" + data);
        String resp = null;
        try {
            resp = HttpRequest.post(url).contentType(HttpRequest.CONTENT_TYPE_JSON, HttpRequest.CHARSET_UTF8)
                    .trustAllCerts().trustAllHosts().send(data)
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
