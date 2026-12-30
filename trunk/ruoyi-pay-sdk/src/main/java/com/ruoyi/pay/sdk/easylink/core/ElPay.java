package com.ruoyi.pay.sdk.easylink.core;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pay.sdk.easylink.model.request.ElPayRequest;
import com.ruoyi.pay.sdk.easylink.model.response.ElPayResponse;

import java.text.SimpleDateFormat;

/**
 * __REDACTED_BRAND__平台交易核心类
 *
 * @author Ben.
 */
public final class ElPay {

    /**
     * 商户交互密钥
     */
    private final String secretKey;

    /**
     * 支付组件
     */
    private Pays pays;

    /**
     * 支付通知组件
     */
    private Nofities nofities;

    /**
     * 查询组件
     */
    private Queries queries;

    /**
     * 退款组件
     */
    private Refunds refunds;

    /**
     * 撤销组件
     */
    private Cancel cancel;

    public ElPay(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    /**
     * 初始化操作
     *
     * @return this
     */
    public ElPay init() {
        this.pays = new Pays(this);
        this.nofities = new Nofities(this);
        this.queries = new Queries(this);
        this.refunds = new Refunds(this);
        this.cancel = new Cancel(this);
        return this;
    }

    /**
     * 调用支付组件
     *
     * @return 支付组件
     */
    public Pays pay() {
        return pays;
    }

    /**
     * 调用通知组件
     *
     * @return 通知组件
     */
    public Nofities nofity() {
        return nofities;
    }

    /**
     * 调用查询组件
     *
     * @return 查询组件
     */
    public Queries query() {
        return queries;
    }

    /**
     * 调用退款组件
     *
     * @return 退款组件
     */
    public Refunds refund() {
        return refunds;
    }

    /**
     * 调用撤销组件
     *
     * @return 撤销组件
     */
    public Cancel cancel() {
        return cancel;
    }
}
