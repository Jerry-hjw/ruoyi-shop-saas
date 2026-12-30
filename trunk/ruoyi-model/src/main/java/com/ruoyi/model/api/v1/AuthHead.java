package com.ruoyi.model.api.v1;

import io.swagger.annotations.ApiModelProperty;

/**
 * 基础头信息(已认证即包含token)
 *
 * @author Ben.
 *
 */
public class AuthHead extends Head {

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
		return "AuthHead [token = "__REDACTED_TOKEN__"]";
	}

}
