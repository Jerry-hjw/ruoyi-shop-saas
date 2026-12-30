package com.ruoyi.common.enums;

/**
 * 子账户类型枚举
 */
public enum SubAccountTypeEnum {

	//
	FROZEN_BALANCE(0, "冻结金额"),
	AVAILABLE_BALANCE(1, "可用余额"),
	;

	private Integer code;

	private String name;

	SubAccountTypeEnum(Integer code, String name) {
		this.code = code;
		this.name = name;
	}

	public int original() {
		return this.code;
	}

	/**
	 * 如果传入的 code 为空, 默认为可用余额
	 *
	 * @param code code
	 * @return SubAccountTypeEnum
	 */
	public static SubAccountTypeEnum convert(Integer code) {
		if (code != null) {
			for (SubAccountTypeEnum subAccountTypeEnum : values()) {
				if (subAccountTypeEnum.code.equals(code)) {
					return subAccountTypeEnum;
				}
			}
		}
		return AVAILABLE_BALANCE;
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
	}
}
