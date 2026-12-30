package com.ruoyi.pay.sdk.easylinkmall.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallRefundRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallRefundResponse;
import com.ruoyi.pay.sdk.easylinkmall.util.SignatureUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.log4j.Logger;

/**
 * __REDACTED_BRAND__网关前台 支付退款组件类
 *
 * @author Ben.
 */
public final class Refunds extends ElComponent {

    private final Logger logger = Logger.getLogger(this.getClass());

    protected Refunds(ElmallPay elmallPay) {
        super(elmallPay);
    }

    /**
     * EL退款
     *
     * @param request EL退款请求对象
     * @return ElRefundResponse对象
     */
    public ElmallRefundResponse refund(String url, ElmallRefundRequest request) {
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
                return JSON.parseObject(resp, ElmallRefundResponse.class);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
                return null;
            }
        }
    }

}
