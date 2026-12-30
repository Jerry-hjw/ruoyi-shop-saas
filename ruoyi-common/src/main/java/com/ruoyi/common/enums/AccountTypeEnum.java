package com.ruoyi.common.enums;

/**
 * 账户类型
 */
public enum AccountTypeEnum {

	//
	SYSTEM(0, "系统账户"),
	DISTRIBUTOR(1, "分销商账户"),
	ALLIANCE_BUSINESS(2, "加盟商账号");

	private Integer code;

	private String name;

	AccountTypeEnum(Integer code, String name) {
		this.code = code;
		this.name = name;
	}

	/**
	 * 如果传入的 code 为空, 则默认为商户账户
	 *
	 * @param code code
	 * @return AccountTypeEnum
	 */
	public static AccountTypeEnum convert(Integer code) {
		for (AccountTypeEnum accountTypeEnum : values()) {
			if (accountTypeEnum.code.equals(code)) {
				return accountTypeEnum;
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
