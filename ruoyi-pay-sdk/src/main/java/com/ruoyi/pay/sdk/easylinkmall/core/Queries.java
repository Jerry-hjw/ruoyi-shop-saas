package com.ruoyi.pay.sdk.easylinkmall.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallBaseRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallPaymentQueryRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallPaymentQueryResponse;
import com.ruoyi.pay.sdk.easylinkmall.model.response.ElmallQueryResponse;
import com.ruoyi.pay.sdk.easylinkmall.util.SignatureUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.log4j.Logger;

/**
 * __REDACTED_BRAND__查询组件类
 *
 * @author Ben.
 */
public final class Queries extends ElComponent {

    private final Logger logger = Logger.getLogger(this.getClass());

    protected Queries(ElmallPay elmallPay) {
        super(elmallPay);
    }

    /**
     * EL查询状态
     *
     * @param request  EL查询状态请求对象
     * @param queryUrl
     * @return ElQueryResponse对象
     */
    public ElmallQueryResponse query(ElmallBaseRequest request, String queryUrl) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setSignature(this.generateSignature(request));
		/*PropertiesConfiguration propertiesConfiguration = PropertiesFileUtil
				.getInstance("shopping-service.properties");*/
        // 3.发送报文至渠道
        String resp = this.postToChannel(queryUrl,
                SignatureUtil.beanToMap(request));
        if (StringUtils.isEmpty(resp)) {
            return null;
        } else {
            try {
                return JSON.parseObject(resp, ElmallQueryResponse.class);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
                return null;
            }
        }
    }

    /**
     * EL交易信息查询
     *
     * @param request EL交易信息查询请求对象
     * @return ElPaymentQueryResponse对象
     */
    public ElmallPaymentQueryResponse elPaymentInfoQuery(String url, ElmallPaymentQueryRequest request) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setSignature(this.generateSignature(request));
        // 3.发送报文至渠道
        //TODO 没有这个路径
        String resp = this.postToChannel(url,
                SignatureUtil.beanToMap(request));
        if (StringUtils.isEmpty(resp)) {
            return null;
        } else {
            try {
                return JSON.parseObject(resp, ElmallPaymentQueryResponse.class);
            } catch (Exception e) {
                logger.error(ExceptionUtils.getStackTrace(e));
                return null;
            }
        }
    }

}
