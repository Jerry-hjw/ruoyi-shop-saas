package com.ruoyi.pay.sdk.easylink.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylink.model.request.ElCancelRequest;
import com.ruoyi.pay.sdk.easylink.model.request.ElRefundRequest;
import com.ruoyi.pay.sdk.easylink.model.response.ElCancelResponse;
import com.ruoyi.pay.sdk.easylink.model.response.ElRefundResponse;
import com.ruoyi.pay.sdk.easylink.util.SignatureUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.log4j.Logger;

import java.util.Map;

/**
 * __REDACTED_BRAND__支付退款组件类
 *
 * @author Ben.
 */
public final class Cancel extends ElComponent {

    private final Logger logger = Logger.getLogger(this.getClass());

    protected Cancel(ElPay elPay) {
        super(elPay);
    }

    /**
     * EL退款
     *
     * @param request EL退款请求对象
     * @return ElRefundResponse对象
     */
    public ElCancelResponse cancel(String url, ElCancelRequest request,String orderId) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setAccessKey(this.generateSignature(request));
        // 3.发送报文至渠道
        Map<String, String> map = SignatureUtil.beanToMap(request);
        map.put("orderId", orderId);
        String resp = this.postToChannel(url, map);
        if (StringUtils.isEmpty(resp)) {
            return null;
        } else {
            try {
                return JSON.parseObject(resp, ElCancelResponse.class);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
                return null;
            }
        }
    }

}
