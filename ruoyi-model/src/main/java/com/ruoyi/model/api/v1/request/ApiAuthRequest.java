package com.ruoyi.model.api.v1.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.model.api.v1.request.head.RequestAuthHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * 基础请求数据模型(已认证即包含token)
 *
 * @author Ben.
 *
 */
public class ApiAuthRequest<Body extends RequestBody> {

	/**
	 * 基础请求头信息
	 */
	@ApiModelProperty(value = "基础请求头信息", required = true)
	protected RequestAuthHead head;

	/**
	 * 基础请求业务数据
	 */
	@ApiModelProperty(value = "请求业务数据", required = true)
	protected Body body;

	public RequestAuthHead getHead() {
		return head;
	}

	public void setHead(RequestAuthHead head) {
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
		return "ApiAuthRequest [head=" + head + ", body=" + body + "]";
	}

}
