package com.ruoyi.shop.customs.dto;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

public class WarehouseResponse implements Serializable {

	private static final long serialVersionUID = -8684108173552688859L;
	
	/**
	 * 返回结果，true-成功，false-失败
	 */
	@JSONField(ordinal = 1)
	private boolean success;
	
	/**
	 * 错误码，如果返回结果是失败，则有错误码
	 */
	@JSONField(ordinal = 2)
	private String errorCode;
	
	/**
	 * 错误信息，如果返回结果是失败，则有错误信息
	 */
	@JSONField(ordinal = 3)
	private String errorMsg;
	
	/**
	 * 保留域，暂时不用
	 */
	@JSONField(ordinal = 4)
	private String data;

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorMsg() {
		return errorMsg;
	}

	public void setErrorMsg(String errorMsg) {
		this.errorMsg = errorMsg;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	
}
