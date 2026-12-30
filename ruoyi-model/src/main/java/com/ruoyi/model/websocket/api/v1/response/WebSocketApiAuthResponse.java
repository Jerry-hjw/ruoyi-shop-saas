package com.ruoyi.model.websocket.api.v1.response;


import com.ruoyi.model.websocket.api.v1.response.body.WebSocketResponseBody;
import com.ruoyi.model.websocket.api.v1.response.head.WebSocketResponseAuthHead;
import io.swagger.annotations.ApiModelProperty;

/**
 * websocket基础响应数据模型(已认证即包含token)
 *
 * @author Ben.
 *
 */
public class WebSocketApiAuthResponse<Body extends WebSocketResponseBody> {

	/**
	 * 基础响应头信息
	 */
	@ApiModelProperty(value = "基础响应头信息", required = true)
	protected WebSocketResponseAuthHead head;

	/**
	 * 基础响应业务数据
	 */
	@ApiModelProperty(value = "响应业务数据", required = true)
	protected Body body;

	public WebSocketResponseAuthHead getHead() {
		return head;
	}

	public void setHead(WebSocketResponseAuthHead head) {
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
		return "WebSocketApiAuthResponse [head=" + head + ", body=" + body + "]";
	}

}
