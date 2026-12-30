package com.ruoyi.model.websocket.api.v1.response;

import com.ruoyi.model.websocket.api.v1.response.body.WebSocketResponseBody;
import com.ruoyi.model.websocket.api.v1.response.head.WebSocketResponseHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * websocket基础响应数据模型
 *
 * @author Ben.
 *
 */
public class WebSocketApiResponse<Body extends WebSocketResponseBody> {

	/**
	 * 基础响应头信息
	 */
	@ApiModelProperty(value = "基础响应头信息", required = true)
	protected WebSocketResponseHead head;

	/**
	 * 基础响应业务数据
	 */
	@ApiModelProperty(value = "响应业务数据", required = true)
	protected Body body;

	public WebSocketResponseHead getHead() {
		return head;
	}

	public void setHead(WebSocketResponseHead head) {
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
		return "WebSocketApiResponse [head=" + head + ", body=" + body + "]";
	}

}
