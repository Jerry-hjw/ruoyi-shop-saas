package com.ruoyi.pay.sdk.easylinkmall.core;

import com.github.kevinsawicki.http.HttpRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallBaseRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallPayResponse;
import com.ruoyi.pay.sdk.easylinkmall.util.SignatureUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.log4j.Logger;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * __REDACTED_BRAND__支付核心组件类
 *
 * @author Ben.
 */
public abstract class ElComponent {

    private static final int HTTP_CONNECT_TIME_OUT = 60;
    private static final int HTTP_READ_TIME_OUT = 60;
    private final Logger logger = Logger.getLogger(this.getClass());
    protected ElmallPay elmallPay;

    public ElComponent(ElmallPay elmallPay) {
        this.elmallPay = elmallPay;
    }

    /**
     * 检查参数合法性
     *
     * @param request 请求参数
     */
    protected void checkParams(ElmallBaseRequest request) {
        ConstraintViolation<ElmallBaseRequest> violation = this.validateBean(request);
        if (violation != null) {
            String errorMessage = "【{0}】参数不正确，错误描述【{1}】";
            errorMessage = MessageFormat.format(errorMessage, violation.getPropertyPath().toString(),
                    violation.getMessage());
            throw new RuntimeException(errorMessage);
        }
    }

    /**
     * 验证签名信息是否正确
     *
     * @param request 请求参数
     */
    protected void validateSignature(ElmallBaseRequest request) {
        String accessKey = this.generateSignature(request);
        if (!request.getSignature().equals(accessKey)) {
            throw new RuntimeException("签名验证失败");
        }
    }

    protected <Bean> ConstraintViolation<Bean> validateBean(Bean bean) {
//        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
//        Validator validator = factory.getValidator();
//        Set<ConstraintViolation<Bean>> violations = validator.validate(bean);
//        if (violations.size() == 0) {
//            return null;
//        }
//        for (ConstraintViolation<Bean> violation : violations) {
//            return violation;
//        }
        return null;
    }

    protected <Bean> ConstraintViolation<Bean> validateBean(Bean bean, String[] propertyNames) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        if (propertyNames == null || propertyNames.length == 0) {
            return null;
        }
        for (int i = 0; i < propertyNames.length; i++) {
            Set<ConstraintViolation<Bean>> violations = validator.validateProperty(bean, propertyNames[i]);
            if (violations.size() == 0) {
                continue;
            }
            for (ConstraintViolation<Bean> violation : violations) {
                return violation;
            }
        }
        return null;
    }

    /**
     * 生成签名信息
     *
     * @param request 基础请求对象
     * @return 签名信息
     */
    public String generateSignature(ElmallBaseRequest request) {
        // 获取验签映射集
        Map<String, String> map = SignatureUtil.getSignatureMap(request);
        List<String> encodeList = SignatureUtil.mapToListBySort(map);
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < encodeList.size(); i++) {
            sb.append(encodeList.get(i)).append("&");
        }
        sb.append(this.elmallPay.getSecretKey());
        logger.info("---------------accessKey source parameter:" + sb.toString().trim());
        String accessKey = DigestUtils.sha256Hex(sb.toString().trim());
        logger.info("---------------accessKey:" + accessKey);
        return accessKey;
    }

    /**
     * 发送对应请求报文至渠道
     *
     * @param url  请求地址
     * @param data 请求数据
     * @return 渠道响应数据
     */
    public String postToChannel(String url, Map<String, String> data) {
        logger.info("---------------request url:" + url);
        logger.info("---------------request parameter:" + data.toString());
        System.out.println("---------------request url:" + url);
        System.out.println("---------------request parameter:" + data);
        String resp;
        try {
            resp = HttpRequest.post(url).trustAllCerts().trustAllHosts().form(data)
                    .connectTimeout(HTTP_CONNECT_TIME_OUT * 1000)
                    .readTimeout(HTTP_READ_TIME_OUT * 1000).body();
            logger.info("---------------response parameter:" + resp);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            logger.error(e.getMessage(), e);
            throw new RuntimeException("连接渠道超时,请重试");
        }
        System.out.println("resp  " + resp);
        return resp;
    }

    /**
     * 构建自动提交表单页面
     *
     * @param elmallPayResponse
     *            __REDACTED_BRAND__支付响应对象
     * @return 提交表单页面
     */
    public String buildPostHTML(ElmallPayResponse elmallPayResponse, String charset) {
        StringBuilder html = new StringBuilder();
        html.append("<script language=\"javascript\">window.onload=function(){document.pay_form.submit();}</script>\n");
        html.append("<form id=\"pay_form\" name=\"pay_form\" action=\"").append(elmallPayResponse.getUrl())
                .append("\" method=\"post\">\n");
        for (String key : elmallPayResponse.getFormData().keySet()) {
            html.append("<input type=\"hidden\" name=\"" + key + "\" value=\"" + elmallPayResponse.getFormData().get(key)
                    + "\">\n");
        }
        html.append("</form>\n");
        return html.toString();
    }

    public String buildEasylinkPostHTML(ElmallPayResponse elmallPayResponse, String charset) {
        StringBuilder html = new StringBuilder();
        html.append(elmallPayResponse.getHtml());
        return html.toString();
    }

}
