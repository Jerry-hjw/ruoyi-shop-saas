package com.ruoyi.pay.sdk.umfDomestic.core;


import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import lombok.Data;

/**
 * umf api
 *
 * @author yuelong.liang
 */
@Data
public class UmfDomesticApi {

    /**
     * 公众号支付相关组件
     */
    private PublicPayment publicPayment;

    /**
     * 订单或退款查询组件
     */
    private PayQuery payQuery;

    /**
     * 退款相关组件
     */
    private GeneralRefund generalRefund;

    /**
     * 报关相关组件
     */
    private RefundQuery refundQuery;

    private Cancel cancel;

    private UmfDomesticToken umfDomesticToken;

    public UmfDomesticApi(PublicPayment publicPayment, PayQuery payQuery, GeneralRefund generalRefund, RefundQuery refundQuery, Cancel cancel) {
        this.publicPayment = publicPayment;
        this.payQuery = payQuery;
        this.generalRefund = generalRefund;
        this.refundQuery = refundQuery;
        this.cancel = cancel;
    }
}
