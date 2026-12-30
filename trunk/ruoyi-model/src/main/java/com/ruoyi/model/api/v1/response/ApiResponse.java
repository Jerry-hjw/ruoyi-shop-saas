package com.ruoyi.model.api.v1.response;


import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.model.api.v1.response.head.ResponseHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * 基础响应数据模型
 *
 * @author Ben.
 *
 */
public class ApiResponse<Body extends ResponseBody> {

	/**
	 * 基础响应头信息
	 */
	@ApiModelProperty(value = "基础响应头信息", required = true)
	protected ResponseHead head;

	/**
	 * 基础响应业务数据
	 */
	@ApiModelProperty(value = "响应业务数据", required = true)
	protected Body body;

	public ResponseHead getHead() {
		return head;
	}

	public void setHead(ResponseHead head) {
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
		return "BaseResponse [head=" + head + ", body=" + body + "]";
	}

}
