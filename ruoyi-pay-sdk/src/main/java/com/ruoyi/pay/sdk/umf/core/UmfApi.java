package com.ruoyi.pay.sdk.umf.core;


import com.ruoyi.pay.sdk.umf.model.UmfToken;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * umf api
 *
 * @author yuelong.liang
 */
public class UmfApi {

    /**
     * 订单相关组件
     */
    private PlaceOrder placeOrder;

    /**
     * 订单或退款查询组件
     */
    private Queries queries;

    /**
     * 退款相关组件
     */
    private RefundApi refundApi;

    /**
     * 报关相关组件
     */
    private ApplyToCustoms applyToCustoms;

    private PrivateKey privateKey;

    private X509Certificate x509Certificate;

    private UmfToken umfToken;

    UmfApi(PrivateKey privateKey, X509Certificate x509Certificate, UmfToken umfToken) {
        this.privateKey = privateKey;
        this.x509Certificate = x509Certificate;
        this.placeOrder = new PlaceOrder(privateKey, x509Certificate, umfToken);
        this.queries = new Queries(privateKey, x509Certificate, umfToken);
        this.refundApi = new RefundApi(privateKey, x509Certificate, umfToken);
        this.applyToCustoms = new ApplyToCustoms(privateKey, x509Certificate, umfToken);
    }

    public UmfApi(PlaceOrder placeOrder, Queries queries, RefundApi refundApi, ApplyToCustoms applyToCustoms) {
        this.placeOrder = placeOrder;
        this.queries = queries;
        this.refundApi = refundApi;
        this.applyToCustoms = applyToCustoms;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(PrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    public X509Certificate getX509Certificate() {
        return x509Certificate;
    }

    public void setX509Certificate(X509Certificate x509Certificate) {
        this.x509Certificate = x509Certificate;
    }

    public UmfToken getUmfToken() {
        return umfToken;
    }

    public void setUmfToken(UmfToken umfToken) {
        this.umfToken = umfToken;
    }

    public PlaceOrder getPlaceOrder() {
        return placeOrder;
    }

    public void setPlaceOrder(PlaceOrder placeOrder) {
        this.placeOrder = placeOrder;
    }

    public Queries getQueries() {
        return queries;
    }

    public void setQueries(Queries queries) {
        this.queries = queries;
    }

    public RefundApi getRefundApi() {
        return refundApi;
    }

    public void setRefundApi(RefundApi refundApi) {
        this.refundApi = refundApi;
    }

    public ApplyToCustoms getApplyToCustoms() {
        return applyToCustoms;
    }

    public void setApplyToCustoms(ApplyToCustoms applyToCustoms) {
        this.applyToCustoms = applyToCustoms;
    }
}
