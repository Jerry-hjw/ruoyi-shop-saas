package com.ruoyi.pay.sdk.easylinkmall.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallCancelRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallCancelResponse;
import com.ruoyi.pay.sdk.easylinkmall.util.SignatureUtil;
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

    protected Cancel(ElmallPay elmallPay) {
        super(elmallPay);
    }

    /**
     * EL退款
     *
     * @param request EL退款请求对象
     * @return ElRefundResponse对象
     */
    public ElmallCancelResponse cancel(String url, ElmallCancelRequest request, String orderId) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setSignature(this.generateSignature(request));
        // 3.发送报文至渠道
        Map<String, String> map = SignatureUtil.beanToMap(request);
        map.put("orderId", orderId);
        String resp = this.postToChannel(url, map);
        if (StringUtils.isEmpty(resp)) {
            return null;
        } else {
            try {
                return JSON.parseObject(resp, ElmallCancelResponse.class);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
                return null;
            }
        }
    }

}
