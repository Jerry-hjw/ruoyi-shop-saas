package com.ruoyi.model.enums;

/**
 * API版本枚举
 *
 * @author Ben.
 *
 */
public enum ApiVersion {
	VERSION_1_0_0("1.0.0", "V1.0.0版本");
	private String code;
	private String name;

	private ApiVersion(String code, String name) {
		this.code = code;
		this.name = name;
	}

	public static ApiVersion convert(String code) {
		for (ApiVersion obj : values()) {
			if (obj.code.equals(code)) {
				return obj;
			}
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
