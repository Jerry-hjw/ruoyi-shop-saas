package com.ruoyi.pay.sdk.easylinkmall.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallPayRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallPayResponse;
import com.ruoyi.pay.sdk.easylinkmall.util.SignatureUtil;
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

    protected Pays(ElmallPay elmallPay) {
        super(elmallPay);
    }

    /**
     * __REDACTED_BRAND__支付
     *
     * @param url     请求地址
     * @param request __REDACTED_BRAND__支付请求对象
     * @return ElPayResponse对象
     */
    public ElmallPayResponse pay(String url, ElmallPayRequest request) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setSignature(this.generateSignature(request));
        // 3.发送报文至渠道
        String resp = this.postToChannel(url, SignatureUtil.beanToMap(request));
        if (StringUtils.isEmpty(resp)) {
            return null;
        } else {
            try {
                if (resp.indexOf("pay_form") >= 0) {
                    ElmallPayResponse response = new ElmallPayResponse();
                    response.setRespCode("00");
                    //对应网关前台返回的paymentInfoId,如果此ID长度变了。这里的代码就要修改 !!!!!!!!!!!!!!!!!!!!!!!
                    if (resp.indexOf("paymentInfoId") >= 0) {
                        response.setPaymentId(resp.substring(resp.indexOf("paymentInfoId=") +  "paymentInfoId=".length(), resp.indexOf("paymentInfoId=") +  "paymentInfoId=".length() + 32));
                    }

                    response.setHtml(resp);
                    return response;
                }
                return JSON.parseObject(resp, ElmallPayResponse.class);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
                return null;
            }
        }
    }

    public static void main(String[] args){
        String aa = "<script language=\"javascript\">window.onload=function(){document.pay_form.submit();}</script>\n<form id=\"pay_form\" name=\"pay_form\" action=\"https://apigw.gnete.com.hk/easyLinkApi/Payment/CreateChannelData?amount=1600.0&currency=344&accessKey=fc72a67fcb2b809fd6b539da12d9e746a424e1f23317aa454ccd8ff362a7f670&paymentInfoId=d0b7ef1180cc422b912420b5a309762b\" method=\"post\">\n</form>\n";

        System.out.println(aa.substring(aa.indexOf("paymentInfoId=") +  "paymentInfoId=".length(), aa.indexOf("paymentInfoId=") +  "paymentInfoId=".length() + 32));
    }
}
