package com.ruoyi.model.api.v1.response;


import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.model.api.v1.response.head.ResponseAuthHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * 基础响应数据模型(已认证即包含token)
 *
 * @author Ben.
 *
 */
public class ApiAuthResponse<Body extends ResponseBody> {

	/**
	 * 基础响应头信息
	 */
	@ApiModelProperty(value = "基础响应头信息", required = true)
	protected ResponseAuthHead head;

	/**
	 * 基础响应业务数据
	 */
	@ApiModelProperty(value = "响应业务数据", required = true)
	protected Body body;

	public ResponseAuthHead getHead() {
		return head;
	}

	public void setHead(ResponseAuthHead head) {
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
		return "BaseAuthResponse [head=" + head + ", body=" + body + "]";
	}

}
