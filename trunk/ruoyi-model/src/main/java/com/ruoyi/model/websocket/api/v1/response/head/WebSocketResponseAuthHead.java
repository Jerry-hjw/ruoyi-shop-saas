package com.ruoyi.model.websocket.api.v1.response.head;

import io.swagger.annotations.ApiModelProperty;

/**
 * websocket基础响应头信息
 *
 * @author Ben.
 *
 */
public class WebSocketResponseAuthHead extends WebSocketResponseHead {

	/**
	 * token认证凭证
	 */
	@ApiModelProperty(value = "token认证凭证", required = true, example = "0XDADASDSADSDA")
	protected String token;

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	@Override
	public String toString() {
		return "ResponseAuthHead [token = "__REDACTED_TOKEN__"]";
	}

}
