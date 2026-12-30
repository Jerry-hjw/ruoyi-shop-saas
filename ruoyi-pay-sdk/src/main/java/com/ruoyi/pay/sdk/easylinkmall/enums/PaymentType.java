package com.ruoyi.pay.sdk.easylinkmall.enums;

/**
 * 交易类型
 * @author Ben.
 *
 */
public enum PaymentType{
	Pay("01","消費"),
	PayCancel("31","消費撤銷"),
	Authorize("02","預授權"),
	AuthorizeCancel("32","預授權撤銷"),
	AuthorizeComplete("03","預授權完成"),
	AuthorizeCompleteCancel("33","預授權完成撤銷"),
	Refund("04","退貨");
	private String code;
	private String name;

	private PaymentType(String code, String name) {
		this.code = code;
		this.name = name;
	}

	public static PaymentType convert(String code) {
		for (PaymentType obj : values()) {
			if (obj.code.equals(code))
				return obj;
		}
		return null;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
