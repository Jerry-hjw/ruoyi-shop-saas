package com.ruoyi.model.exception;

/**
 * API响应码容器
 *
 * @author Ben.
 *
 */
public class ApiRespCode {
	protected String code;
	protected String message;

	public ApiRespCode() {
	}

	public ApiRespCode(String code) {
		this.setCode(code);
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
		this.message = ApiErrorCode.convert(code).getMessage();
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public ApiRespCode(String code, String message) {
		super();
		this.code = code;
		this.message = message;
	}
}
