package com.ruoyi.pay.sdk.umf.core;


import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.CustomsDeclarationResponse;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
import com.umf.api.payments.Amount;
import com.umf.api.payments.CustomsDeclaration;
import com.umf.api.payments.Link;
import com.umf.api.payments.SubOrder;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * 报关接口
 *
 * @author yuelong.liang
 */
public class ApplyToCustoms extends UmfComponent {

	public ApplyToCustoms() {
	}

	public ApplyToCustoms(PrivateKey privateKey, X509Certificate x509Certificate, UmfToken umfToken) {
		super(privateKey, x509Certificate, umfToken);
	}

	/**
	 * 报关
	 *
	 * @param paymentId      paymentId, 下单成功后返回
	 * @param customsId      海关编码，见 UmfCustomsEnum
	 * @param freightAmount  支付运费 amount
	 * @param taxAmount      海关税 amount
	 * @param subOrderAmount 订单金额 amount
	 * @param ecPlatId       商户海关备案编号
	 * @param notifyUrl      商户接收通知地址，从 UMF 接收地址
	 * @param subOrder       subOrder
	 * @return CustomsDeclarationResponse
	 */
	public CustomsDeclarationResponse customsDeclaration(String paymentId, String customsId, String merCustomsCode, Amount freightAmount, Amount taxAmount, Amount subOrderAmount, String ecPlatId, String notifyUrl, SubOrder subOrder) {
		CustomsDeclaration customsDeclaration = new CustomsDeclaration();
		customsDeclaration.setCustomsId(customsId);
		customsDeclaration.setMerCustomsCode(merCustomsCode);
		customsDeclaration.setFreightAmount(freightAmount);
		customsDeclaration.setTaxAmount(taxAmount);
		customsDeclaration.setSubOrderAmount(subOrderAmount);
		customsDeclaration.setEcPlatId(ecPlatId);
		customsDeclaration.setNotifyUrl(notifyUrl);
		customsDeclaration.setSubOrder(subOrder);
		return post(UmfUrlUtils.getApplyToCustoms(paymentId), customsDeclaration, CustomsDeclarationResponse.class);
	}

	/**
	 * 报关
	 *
	 * @param paymentId          paymentId, 下单成功后返回
	 * @param customsDeclaration 报关实体
	 * @return CustomsDeclarationResponse
	 */
	public CustomsDeclarationResponse customsDeclaration(String paymentId, CustomsDeclaration customsDeclaration) {
		return post(UmfUrlUtils.getApplyToCustoms(paymentId), customsDeclaration, CustomsDeclarationResponse.class);
	}

	/**
	 * 报关状态查询
	 *
	 * @param customsDeclarationId 报关 id
	 * @return CustomsDeclarationResponse
	 */
	public CustomsDeclarationResponse customsDeclarationQuery(String customsDeclarationId) {
		return get(UmfUrlUtils.getCustomsDeclarations(customsDeclarationId).replaceFirst("https", "http"), CustomsDeclarationResponse.class);
	}

	/**
	 * 报关状态查询
	 *
	 * @param selfLink 报关后返回的 link
	 * @return CustomsDeclarationResponse
	 */
	public CustomsDeclarationResponse customsDeclarationQueryByLink(Link selfLink) {
		return get(selfLink.getHref(), CustomsDeclarationResponse.class);
	}

	/**
	 * 报关状态查询
	 *
	 * @param link 报关后返回的 link
	 * @return CustomsDeclarationResponse
	 */
	public CustomsDeclarationResponse customsDeclarationQueryByLink(String link) {
		return get(link, CustomsDeclarationResponse.class);
	}

}
