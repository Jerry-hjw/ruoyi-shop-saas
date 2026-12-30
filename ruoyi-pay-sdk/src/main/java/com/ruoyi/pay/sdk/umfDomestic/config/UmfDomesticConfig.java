package com.ruoyi.pay.sdk.umfDomestic.config;



import com.ruoyi.pay.sdk.umf.service.IUmfTokenService;
import com.ruoyi.pay.sdk.umfDomestic.core.*;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.umf.api.service.UmfServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * 联动支付配置文件
 *
 * @author yuelong.liang
 */
@PropertySource("classpath:/pay/umfDomestic/umfDomestic.properties")
@Configuration
public class UmfDomesticConfig {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${umf.domestic.mer.id}")
    private String merId;

    @Value("${umf.domestic.p8.path}")
    private String p8Path;

    @Value("${umf.domestic.base.url}")
    private String baseUrl;

    @Value("${umf.domestic.frontend.url}")
    private String frontendUrl;

    @Value("${umf.domestic.backend.url}")
    private String backendUrl;

    @Value("${umf.domestic.public.notify.url}")
    private String publicNotifyUrl;

    @Value("${umf.domestic.notify.refund.url}")
    private String notifyRefundUrl;

    @Value("${umf.domestic.notify.wx.url}")
    private String notifyWxUrl;

    private IUmfTokenService umfTokenService;

    @Bean
    public UmfDomesticToken umfDomesticToken() {
        UmfDomesticToken umfDomesticToken = new UmfDomesticToken();
        umfDomesticToken.setUmfService(new UmfServiceImpl(merId,p8Path));
        return umfDomesticToken;
    }


    /**
     * 联动公众号支付下单组件
     * 配置的原因为需要对组件进行切面
     * 以下的其他组件配置为同样的原因
     *
     * @param umfDomesticToken           联动支付请求 token
     * @return PlaceOrder
     */
    @Bean
    public PublicPayment umfPublicPayment(UmfDomesticToken umfDomesticToken) {
        return new PublicPayment(umfDomesticToken);
    }

    @Bean
    public PayQuery umfPayQuery(UmfDomesticToken umfDomesticToken) {
        return new PayQuery(umfDomesticToken);
    }

    @Bean
    public Cancel umfCancel(UmfDomesticToken umfDomesticToken) {
        return new Cancel(umfDomesticToken);
    }

    @Bean
    public GeneralRefund umfRefund(UmfDomesticToken umfDomesticToken) {
        return new GeneralRefund(umfDomesticToken);
    }

    @Bean
    public RefundQuery umfRefundQuery(UmfDomesticToken umfDomesticToken) {
        return new RefundQuery(umfDomesticToken);
    }

    @Bean
    public UmfDomesticApi umfDomesticApi(UmfDomesticToken umfDomesticToken, PublicPayment publicPayment, PayQuery payQuery, GeneralRefund generalRefund, RefundQuery refundQuery, Cancel cancel) {
        UmfDomesticApi umfDomesticApi = new UmfDomesticApi(publicPayment, payQuery, generalRefund, refundQuery,cancel);
        umfDomesticApi.setUmfDomesticToken(umfDomesticToken);
        return umfDomesticApi;
    }

    public void setNotifyUrl(String frontendUrl, String backendUrl, String publicNotifyUrl, String notifyRefundUrl, String notifyWxUrl) {
        this.frontendUrl = frontendUrl;
        this.backendUrl = backendUrl;
        this.publicNotifyUrl = publicNotifyUrl;
        this.notifyRefundUrl = notifyRefundUrl;
        this.notifyWxUrl = notifyWxUrl;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getFrontendUrl() {
        return frontendUrl;
    }

    public String getBackendUrl() {
        return backendUrl;
    }

    public String getPublicNotifyUrl() {
        return publicNotifyUrl;
    }

    public void setPublicNotifyUrl(String publicNotifyUrl) {
        this.publicNotifyUrl = publicNotifyUrl;
    }

    public String getNotifyRefundUrl() {
        return notifyRefundUrl;
    }

    public String getNotifyWxUrl() {
        return notifyWxUrl;
    }
}
