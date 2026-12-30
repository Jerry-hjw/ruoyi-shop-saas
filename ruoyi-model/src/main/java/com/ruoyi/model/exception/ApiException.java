package com.ruoyi.model.exception;

/**
 * API业务逻辑异常
 *
 * @author Ben.
 *
 */
@SuppressWarnings("serial")
public class ApiException extends RuntimeException {
	protected String code;
	protected String message;

	public ApiException(String message) {
		super(message);
	}

	public ApiException(ApiRespCode apiRespCode) {
		super("code:" + apiRespCode.getCode() + "---message:" + apiRespCode.getMessage());
		this.code = apiRespCode.getCode();
		this.message = apiRespCode.getMessage();
	}

	public ApiException(String code, String message) {
		super("code:" + code + "---message:" + message);
		this.code = code;
		this.message = message;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
