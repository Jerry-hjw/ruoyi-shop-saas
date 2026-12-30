package com.ruoyi.pay.sdk.easylink.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylink.model.request.ElRefundRequest;
import com.ruoyi.pay.sdk.easylink.model.response.ElRefundResponse;
import com.ruoyi.pay.sdk.easylink.util.SignatureUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.log4j.Logger;

/**
 * __REDACTED_BRAND__支付退款组件类
 *
 * @author Ben.
 */
public final class Refunds extends ElComponent {

    private final Logger logger = Logger.getLogger(this.getClass());

    protected Refunds(ElPay elPay) {
        super(elPay);
    }

    /**
     * EL退款
     *
     * @param request EL退款请求对象
     * @return ElRefundResponse对象
     */
    public ElRefundResponse refund(String url, ElRefundRequest request) {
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
                return JSON.parseObject(resp, ElRefundResponse.class);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
                return null;
            }
        }
    }

}
