package com.ruoyi.pay.sdk.umf.config;

import com.ruoyi.pay.sdk.umf.core.*;
import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.OauthRequest;
import com.ruoyi.pay.sdk.umf.util.CertUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * 联动支付配置文件
 *
 * @author yuelong.liang
 */
@PropertySource("classpath:/pay/umf/umf.properties")
@Configuration
public class UmfConfig {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${umf.client.id}")
    private String clientId;

    @Value("${umf.client.secret}")
    private String clientSecret;

    @Value("${umf.p8.path}")
    private String p8Path;

    @Value("${umf.cert.path}")
    private String certPath;

//    @Value("${umf.base.url}")
//    private String baseUrl;

    @Value("${umf.frontend.url}")
    private String frontendUrl;

    @Value("${umf.backend.url}")
    private String backendUrl;

    @Value("${umf.customs.notify.url}")
    private String customsNotifyUrl;

    @Value("${umf.notify.refund.url}")
    private String notifyRefundUrl;

    @Value("${umf.notify.wx.url}")
    private String notifyWxUrl;
//
//    private IUmfTokenService umfTokenService;

    @Bean
    public UmfToken umfToken() {
       // return umfTokenService.queryOne("FROM UmfToken");
        return new UmfToken();
    }

    @Bean
    public OauthRequest oauthRequest() {
        OauthRequest oauthRequest = new OauthRequest();
        oauthRequest.setClientId(clientId);
        oauthRequest.setClientSecret(clientSecret);
        return oauthRequest;
    }

//    /**
//     * 银行卡列表
//     *
//     * @return bankList
//     */
//    //@Bean(name = "umfBankList")
//    public List<Bank> umfBankList(UmfToken token) {
//		Map<String, Object> response = GsonUtils.jsonToObject(HttpUtils.doGet(UmfUrlUtils.getBankList(), token.getToken()), new TypeToken<Map<String, Object>>(){}.getType());
//		if (response != null) {
//            String bankListJson = GsonUtils.objectToJson(response.get("banks"));
//			List<Bank> banks =  GsonUtils.jsonToObject(bankListJson, new TypeToken<List<Bank>>(){}.getType());
//            return banks;
//		}
//		logger.error("umf get banks error");
//		return null;
//    }

    /**
     * 联动支付 RSA 密钥
     *
     * @return PrivateKey
     */
    @Bean
    public PrivateKey umfPrivateKey() {
        logger.info(p8Path);
        return CertUtils.loadRsaPrivateKey(this.getClass().getClassLoader().getResourceAsStream(p8Path));
    }

    /**
     * 联动支付证书
     *
     * @return X509Certificate
     */
    @Bean
    public X509Certificate umfX509Certificate() {
        logger.info(certPath);
        return CertUtils.loadX509Certificate(this.getClass().getClassLoader().getResourceAsStream(certPath));
    }

    /**
     * 联动支付下单组件
     * 配置的原因为需要对组件进行切面
     * 以下的其他组件配置为同样的原因
     *
     * @param umfPrivateKey      联动支付 RSA 密钥
     * @param umfX509Certificate 联动支付证书
     * @param umfToken           联动支付请求 token
     * @return PlaceOrder
     */
    @Bean
    public PlaceOrder umfPlaceOrder(PrivateKey umfPrivateKey, X509Certificate umfX509Certificate, UmfToken umfToken) {
        return new PlaceOrder(umfPrivateKey, umfX509Certificate, umfToken);
    }

    @Bean
    public Queries umfQueries(PrivateKey umfPrivateKey, X509Certificate umfX509Certificate, UmfToken umfToken) {
        return new Queries(umfPrivateKey, umfX509Certificate, umfToken);
    }

    @Bean
    public RefundApi umfRefundApi(PrivateKey umfPrivateKey, X509Certificate umfX509Certificate, UmfToken umfToken) {
        return new RefundApi(umfPrivateKey, umfX509Certificate, umfToken);
    }

    @Bean
    public ApplyToCustoms umfApplyToCustoms(PrivateKey umfPrivateKey, X509Certificate umfX509Certificate, UmfToken umfToken) {
        return new ApplyToCustoms(umfPrivateKey, umfX509Certificate, umfToken);
    }

    @Bean
    public UmfApi umfApi(PrivateKey umfPrivateKey, X509Certificate umfX509Certificate, UmfToken umfToken, PlaceOrder umfPlaceOrder, Queries umfQueries, RefundApi umfRefundApi, ApplyToCustoms umfApplyToCustoms) {
        UmfApi umfApi = new UmfApi(umfPlaceOrder, umfQueries, umfRefundApi, umfApplyToCustoms);
        umfApi.setPrivateKey(umfPrivateKey);
        umfApi.setX509Certificate(umfX509Certificate);
        umfApi.setUmfToken(umfToken);
        return umfApi;
    }

    public void setNotifyUrl(String frontendUrl, String backendUrl, String customsNotifyUrl, String notifyRefundUrl, String notifyWxUrl) {
        this.frontendUrl = frontendUrl;
        this.backendUrl = backendUrl;
        this.customsNotifyUrl = customsNotifyUrl;
        this.notifyRefundUrl = notifyRefundUrl;
        this.notifyWxUrl = notifyWxUrl;
    }

//    public String getClientId() {
//        return clientId;
//    }
//
//    public String getClientSecret() {
//        return clientSecret;
//    }
//
//    public String getP8Path() {
//        return p8Path;
//    }
//
//    public String getCertPath() {
//        return certPath;
//    }
//
//    public String getBaseUrl() {
//        return baseUrl;
//    }

    public String getFrontendUrl() {
        return frontendUrl;
    }

    public String getBackendUrl() {
        return backendUrl;
    }

//    public String getCustomsNotifyUrl() {
//        return customsNotifyUrl;
//    }

    public String getNotifyRefundUrl() {
        return notifyRefundUrl;
    }

    public String getNotifyWxUrl() {
        return notifyWxUrl;
    }
}
