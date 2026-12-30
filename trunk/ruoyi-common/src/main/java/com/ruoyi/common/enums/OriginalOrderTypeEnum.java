package com.ruoyi.common.enums;

/**
 * 原始单据类型
 */
public enum OriginalOrderTypeEnum {

	// 初始记录
	WITHDRAW(0, "提现"),
	ORDER(1, "订单"),
	REFUND(2, "退款"),
	B2B_ORDER(3, "内部销售")
	;

	private Integer code;

	private String name;

	OriginalOrderTypeEnum(Integer code, String name) {
		this.code = code;
		this.name = name;
	}

	public int original() {
		return this.code;
	}

	public static OriginalOrderTypeEnum convert(Integer code) {
		if (code != null) {
			for (OriginalOrderTypeEnum type : values()) {
				if (code.equals(type.code)) {
					return type;
				}
			}
		}
		return null;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}}
