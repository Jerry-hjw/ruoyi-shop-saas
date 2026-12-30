package com.ruoyi.model.api.v1.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.model.api.v1.request.head.RequestHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * 基础请求数据模型
 *
 * @author Ben.
 *
 */

public class ApiRequest<Body extends RequestBody> {

	/**
	 * 基础请求头信息
	 */
	@ApiModelProperty(value = "基础请求头信息", required = true)
	protected RequestHead head;

	/**
	 * 基础请求业务数据
	 */
	@ApiModelProperty(value = "请求业务数据", required = true)
	protected Body body;

	public RequestHead getHead() {
		return head;
	}

	public void setHead(RequestHead head) {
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
		return "ApiRequest [head=" + head + ", body=" + body + "]";
	}

}
