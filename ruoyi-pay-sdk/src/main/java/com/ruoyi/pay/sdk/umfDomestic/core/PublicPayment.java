package com.ruoyi.pay.sdk.umfDomestic.core;


import com.ruoyi.pay.sdk.umf.core.UmfComponent;
import com.ruoyi.pay.sdk.umf.core.build.PaymentBuilder;
import com.ruoyi.pay.sdk.umf.model.BankCode;
import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.PlaceOrderResponse;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.JsonUtils;
import com.ruoyi.pay.sdk.umf.util.SignPaymentUtils;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
import com.ruoyi.pay.sdk.umfDomestic.constant.UmfUrlConstant;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.ruoyi.pay.sdk.umfDomestic.model.request.UmfDomesticPublicPaymentRequest;
import com.umf.api.payments.BankCard;
import com.umf.api.payments.Order;
import com.umf.api.payments.Payment;
import com.umf.api.payments.RiskInfo;
import com.umf.api.payments.enums.BusinessType;
import com.umf.api.payments.enums.InterfaceType;
import com.umf.api.payments.enums.PaymentMethod;
import com.umf.api.service.UmfServiceImpl;
import org.springframework.beans.BeanUtils;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Map;

/**
 * 公众号支付组件
 *
 * @author ruoyi
 */
public class PublicPayment extends UmfDomesticComponent {

    public PublicPayment() {
    }

    public PublicPayment(UmfDomesticToken umfDomesticToken) {
        super(umfDomesticToken);
    }

    /**
     * 下单
     *
     * @param request request
     * @return PlaceOrderResponse
     */
    public String placeOrder(UmfDomesticPublicPaymentRequest request) {

        return UmfUrlConstant.PUBLIC_URL + umfDomesticToken.getUmfService().PublicPaymentMap(JsonUtils.fromJson(JsonUtils.toJson(request),Map.class));
    }

}
