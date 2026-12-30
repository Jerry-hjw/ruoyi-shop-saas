package com.ruoyi.pay.sdk.umf.enums;

/**
 * 联动支付 response links 中每个链接对应的名称
 *
 * @author yuelong.liang
 */
public enum UmfLinkNameEnums {

	/**
	 * 代表订单状态的链接名
	 */
	SELF("self", "查询订单状态"),
	REFUND("refund", "退款"),
	ASYNCHRONOUS_REFUND("asynchronous_refund", "异步退款"),
	SELF_PAYMENT_REFUND("self_payment_refund", "订单及退费查询"),
	APPLY_TO_CUSTOMS("apply_to_customs", "报关"),
	APPLY_TO_CIQ("apply_to_ciq", "报国检"),
	UPAY("upay", "收银台"),
	PARENT_PAYMENT("parent_payment", ""),
	SMS_VERIFY("sms_verify", "短信验证码"),
	CONFIRM("confirm", "确认付款"),
	// 微信支付
	WE_CHAT("weChat", "微信支付");

	private String ref;

	private String name;

	UmfLinkNameEnums(String ref, String name) {
		this.ref = ref;
		this.name = name;
	}

	public String getRef() {
		return ref;
	}

	public void setRef(String ref) {
		this.ref = ref;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}}
