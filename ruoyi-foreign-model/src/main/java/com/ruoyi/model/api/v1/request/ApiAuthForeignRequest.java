package com.ruoyi.model.api.v1.request;

import com.ruoyi.model.api.v1.AuthForeignHead;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

/**
 * 基础请求数据模型(已认证即包含Header)
 *
 * @author Ben.
 *
 */
public class ApiAuthForeignRequest<Body extends RequestBody> {

	/**
	 * 基础请求头信息
	 */
	@ApiModelProperty(value = "基础请求头信息", required = true)
	protected AuthForeignHead head;

	/**
	 * 基础请求业务数据
	 */
	@ApiModelProperty(value = "请求业务数据", required = true)
	protected Body body;

	public AuthForeignHead getHead() {
		return head;
	}

	public void setHead(AuthForeignHead head) {
		this.head = head;
	}

	public Body getBody() {
		return body;
	}

	public void setBody(Body body) {
		this.body = body;
	}

	@Override
	public String toString() {
		return "ApiAuthForeignRequest [head=" + head + ", body=" + body + "]";
	}

}
