package com.ruoyi.pay.sdk.wx.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import com.ruoyi.pay.sdk.wx.enums.WxTokenReturnCodeEnum;

/**
 * 获取 token 或 ticket response
 *
 * @author yuelong.liang
 */
public class TokenResponse {

	private Integer errcode;

	private String errmsg;

	private String ticket;

	@JSONField(name = "expires_in")
	private Integer expiresIn;

	@JSONField(name = "access_token")
	private String accessToken;

	public boolean isSuccess() {
		return errcode == null || WxTokenReturnCodeEnum.SUCCESS.getCode().equals(errcode);
	}

	public Integer getErrcode() {
		return errcode;
	}

	public void setErrcode(Integer errcode) {
		this.errcode = errcode;
	}

	public String getErrmsg() {
		return errmsg;
	}

	public void setErrmsg(String errmsg) {
		this.errmsg = errmsg;
	}

	public String getTicket() {
		return ticket;
	}

	public void setTicket(String ticket) {
		this.ticket = ticket;
	}

	public Integer getExpiresIn() {
		return expiresIn;
	}

	public void setExpiresIn(Integer expiresIn) {
		this.expiresIn = expiresIn;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
}
